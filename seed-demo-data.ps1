<#
.SYNOPSIS
    Наполняет dev-базу TrackFit тестовыми данными.

.DESCRIPTION
    Создаёт (или обновляет) аккаунт demo и заново заполняет его данные:
    группы мышц, упражнения, типы тренировок, тренировки и подходы за последние полгода.

    Скрипт работает только с dev-базой из docker-compose.yml. Если запущен
    prod-контейнер trackfit-app, скрипт откажется работать.

    Повторный запуск удаляет данные аккаунта demo и создаёт их заново,
    пароль сбрасывается на указанный.

.PARAMETER Password
    Пароль аккаунта demo. По умолчанию demo12345.

.EXAMPLE
    .\seed-demo-data.ps1

.EXAMPLE
    .\seed-demo-data.ps1 -Password 'my-test-password'
#>
[CmdletBinding()]
param(
    [string]$Password = 'demo12345'
)

$ErrorActionPreference = 'Stop'

# Вывод (в том числе при перенаправлении в файл или в другой процесс) пишем в UTF-8,
# иначе русский текст зависит от кодовой страницы консоли Windows.
$OutputEncoding = New-Object System.Text.UTF8Encoding($false)
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)

$root = $PSScriptRoot
$composeFile = Join-Path $root 'docker-compose.yml'

if ($Password.Length -lt 8) {
    throw 'Пароль должен содержать минимум 8 символов (требование приложения).'
}

if (-not (Test-Path $composeFile)) {
    throw "Не найден docker-compose.yml: $composeFile"
}

$compose = @('compose', '-f', $composeFile, '--project-directory', $root)

# 1. Защита от запуска против production-стека: он поднимает контейнер trackfit-app.
$running = @(& docker ps --format '{{.Names}}')
if ($LASTEXITCODE -ne 0) {
    throw 'Docker недоступен. Запустите Docker Desktop и повторите.'
}

if ($running -contains 'trackfit-app') {
    throw 'Запущен prod-контейнер trackfit-app. Скрипт наполняет только dev-базу из docker-compose.yml.'
}

# 2. Dev-база: поднимаем, если она ещё не запущена (операция идемпотентная).
#    docker compose пишет статус в stderr, поэтому на время вызова ослабляем
#    ErrorActionPreference: иначе PowerShell 5.1 считает это ошибкой.
Write-Host 'Поднимаю dev-базу…' -ForegroundColor DarkGray
$previousPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$upOutput = & docker @compose up -d --wait postgres 2>&1
$upExitCode = $LASTEXITCODE
$ErrorActionPreference = $previousPreference

if ($upExitCode -ne 0) {
    $upOutput | ForEach-Object { Write-Host $_ }
    throw 'Не удалось запустить dev-базу. Проверьте, что Docker Desktop работает.'
}

function Invoke-Psql {
    param([string]$Query)

    $previousPreference = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $result = & docker @compose exec -T postgres psql -U postgres -d trackfit -v ON_ERROR_STOP=1 -tAc $Query
    $exitCode = $LASTEXITCODE
    $ErrorActionPreference = $previousPreference

    if ($exitCode -ne 0) {
        throw 'Запрос к базе завершился с ошибкой.'
    }

    return @($result) -join "`n"
}

# 3. Схему создаёт Flyway при первом запуске приложения.
if (-not (Invoke-Psql "select to_regclass('public.users')").Trim()) {
    throw 'Схема не найдена. Запустите приложение хотя бы один раз: .\mvnw.cmd spring-boot:run'
}

# 4. PBKDF2 в том же формате, что Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8():
#    hex(16-байтная соль) + hex(32-байтный ключ), 310000 итераций, HMAC-SHA256.
function New-PasswordHash {
    param([string]$PlainPassword)

    $salt = New-Object byte[] 16
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($salt) } finally { $rng.Dispose() }

    $kdf = New-Object System.Security.Cryptography.Rfc2898DeriveBytes(
        $PlainPassword,
        $salt,
        310000,
        [System.Security.Cryptography.HashAlgorithmName]::SHA256
    )
    try { $key = $kdf.GetBytes(32) } finally { $kdf.Dispose() }

    return (($salt + $key | ForEach-Object { $_.ToString('x2') }) -join '')
}

$passwordHash = New-PasswordHash $Password

# 5. SQL передаётся в контейнер через stdin (см. ниже).
$sql = @'
\set ON_ERROR_STOP on
begin;

-- Аккаунт demo: создаётся один раз, пароль обновляется при каждом запуске.
insert into users (id, username, password, updated, created)
values (gen_random_uuid(), 'demo', :'password_hash', now(), now())
on conflict (username) do update
    set password = excluded.password,
        updated = now();

-- Старые remember-me токены этого аккаунта больше не нужны.
delete from persistent_logins where username = 'demo';

-- Данные demo пересоздаются с нуля, чужие записи не затрагиваются.
delete from working_sets
where owner_id = (select id from users where username = 'demo');
delete from workouts
where owner_id = (select id from users where username = 'demo');
delete from exercises
where owner_id = (select id from users where username = 'demo');
delete from target_muscles
where owner_id = (select id from users where username = 'demo');
delete from workout_types
where owner_id = (select id from users where username = 'demo');

with owner as (select id from users where username = 'demo')
insert into target_muscles (id, title, owner_id, updated, created)
select gen_random_uuid(), muscle, owner.id, now(), now()
from owner, (values
    ('Грудь'),
    ('Спина'),
    ('Ноги'),
    ('Плечи'),
    ('Бицепс'),
    ('Трицепс'),
    ('Пресс')
) as muscles(muscle);

with owner as (select id from users where username = 'demo')
insert into workout_types (id, title, owner_id, updated, created)
select gen_random_uuid(), kind, owner.id, now(), now()
from owner, (values
    ('Силовая'),
    ('Функциональная'),
    ('Кардио'),
    ('Растяжка')
) as kinds(kind);

with owner as (select id from users where username = 'demo'),
exercises(exercise, muscle) as (values
    ('Жим штанги лёжа', 'Грудь'),
    ('Жим гантелей на наклонной скамье', 'Грудь'),
    ('Разводка гантелей', 'Грудь'),
    ('Тяга штанги в наклоне', 'Спина'),
    ('Тяга вертикального блока', 'Спина'),
    ('Становая тяга', 'Спина'),
    ('Приседания со штангой', 'Ноги'),
    ('Румынская тяга', 'Ноги'),
    ('Жим ногами', 'Ноги'),
    ('Выпады с гантелями', 'Ноги'),
    ('Жим штанги стоя', 'Плечи'),
    ('Махи гантелями в стороны', 'Плечи'),
    ('Подъём штанги на бицепс', 'Бицепс'),
    ('Молотки с гантелями', 'Бицепс'),
    ('Французский жим', 'Трицепс'),
    ('Разгибание на блоке', 'Трицепс'),
    ('Скручивания', 'Пресс'),
    ('Планка', 'Пресс')
)
insert into exercises (id, title, target_muscle_id, owner_id, updated, created)
select gen_random_uuid(), e.exercise, m.id, owner.id, now(), now()
from exercises e
cross join owner
join target_muscles m
    on m.title = e.muscle
   and m.owner_id = owner.id;

-- Тренировки каждые три дня за полгода, с разными типами.
with owner as (select id from users where username = 'demo')
insert into workouts (id, date_time, workout_type_id, owner_id, updated, created)
select gen_random_uuid(),
       now() - (day || ' days')::interval - interval '2 hours',
       case
           when day % 21 = 0 then (select id from workout_types where title = 'Растяжка' and owner_id = owner.id)
           when day % 9 = 0 then (select id from workout_types where title = 'Кардио' and owner_id = owner.id)
           when day % 4 = 0 then (select id from workout_types where title = 'Функциональная' and owner_id = owner.id)
           else (select id from workout_types where title = 'Силовая' and owner_id = owner.id)
       end,
       owner.id,
       now(),
       now()
from owner, generate_series(0, 177, 3) as day;

-- По 4 упражнения на тренировку (выбор зависит от самой тренировки) и по 3-4 подхода.
insert into working_sets (id, repetitions, weight_kg, workout_id, exercise_id, owner_id, updated, created)
select gen_random_uuid(),
       6 + floor(random() * 9)::int,
       case
           when exercise.title in ('Скручивания', 'Планка') then 0
           else round((20 + random() * 90)::numeric, 1)::double precision
       end,
       workout.id,
       exercise.id,
       workout.owner_id,
       workout.created,
       workout.created
from workouts workout
cross join lateral (
    select exercise.id, exercise.title
    from exercises exercise
    where exercise.owner_id = workout.owner_id
    order by md5(exercise.id::text || workout.id::text)
    limit 4
) exercise
cross join lateral generate_series(1, 3 + (hashtext(workout.id::text) & 1)) as set_number;

commit;
'@

$psqlArgs = @(
    'exec', '-T', 'postgres',
    'psql', '-U', 'postgres', '-d', 'trackfit',
    '-v', 'ON_ERROR_STOP=1',
    '-v', "password_hash=$passwordHash"
)

$previousPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$output = $sql | & docker @compose @psqlArgs 2>&1
$psqlExitCode = $LASTEXITCODE
$ErrorActionPreference = $previousPreference

if ($psqlExitCode -ne 0) {
    $output | ForEach-Object { Write-Host $_ }
    throw 'Не удалось заполнить базу тестовыми данными.'
}

$summary = Invoke-Psql @"
select format(
    'тренировок: %s, подходов: %s, упражнений: %s, групп мышц: %s, типов тренировок: %s',
    (select count(*) from workouts w join users u on u.id = w.owner_id where u.username = 'demo'),
    (select count(*) from working_sets s join users u on u.id = s.owner_id where u.username = 'demo'),
    (select count(*) from exercises e join users u on u.id = e.owner_id where u.username = 'demo'),
    (select count(*) from target_muscles m join users u on u.id = m.owner_id where u.username = 'demo'),
    (select count(*) from workout_types t join users u on u.id = t.owner_id where u.username = 'demo')
)
"@

Write-Host ''
Write-Host 'Готово. Dev-база заполнена тестовыми данными.' -ForegroundColor Green
Write-Host "Аккаунт: demo / $Password"
Write-Host "Данные:  $summary"
Write-Host ''
Write-Host 'Откройте http://localhost:8080 и войдите этим аккаунтом.' -ForegroundColor DarkGray
