'use strict';

const API = '/api/v1';

const RESOURCES = {
  workouts: '/workouts',
  'working-sets': '/working-sets',
  exercises: '/exercises',
  'target-muscles': '/target-muscles',
  'workout-types': '/workout-types',
};

const data = {
  workouts: [],
  'working-sets': [],
  exercises: [],
  'target-muscles': [],
  'workout-types': [],
};

const state = {
  view: 'workouts',
  workoutId: null,
  search: '',
  rangeDays: 0,
  loaded: false,
  error: false,
  editing: null,
  deleting: null,
  user: null,
  authMode: 'login',
  revision: 0,
};

// Remembers which screen was drawn last so the entrance animation only plays
// on real navigation (tab switch, workout, period) and not on every re-render.
let renderedScreen = '';

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, character => ({
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;',
}[character]));

const dateTimeFormatter = new Intl.DateTimeFormat('ru-RU', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});

const formatDateTime = value => (value ? dateTimeFormatter.format(new Date(value)) : '—');

function toLocalInput(value) {
  const date = value ? new Date(value) : new Date();
  const pad = number => String(number).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

const lookup = (key, id) => data[key].find(item => item.id === id);

function plural(count, forms) {
  const mod100 = Math.abs(count) % 100;
  const mod10 = mod100 % 10;
  if (mod100 > 10 && mod100 < 20) return forms[2];
  if (mod10 > 1 && mod10 < 5) return forms[1];
  if (mod10 === 1) return forms[0];
  return forms[2];
}

function sortedOptions(key, label) {
  return [...data[key]]
    .sort((a, b) => label(a).localeCompare(label(b), 'ru'))
    .map(item => ({ value: item.id, label: label(item) }));
}

function workoutLabel(workout) {
  const type = lookup('workout-types', workout.workoutTypeId)?.title ?? 'Тренировка';
  return `${formatDateTime(workout.dateTime)} — ${type}`;
}

function lastSetForWorkout(workoutId) {
  return data['working-sets']
    .filter(set => set.workoutId === workoutId)
    .sort((a, b) => new Date(b.created) - new Date(a.created))[0] ?? null;
}

const CHART_COLORS = 10;
const chartColor = index => `var(--chart-${(index % CHART_COLORS) + 1})`;
const DONUT_RADIUS = 44;
const DONUT_CIRCUMFERENCE = 2 * Math.PI * DONUT_RADIUS;

const numberFormatter = new Intl.NumberFormat('ru-RU');
const shortDateFormatter = new Intl.DateTimeFormat('ru-RU', { day: '2-digit', month: '2-digit' });
const monthYearFormatter = new Intl.DateTimeFormat('ru-RU', { day: '2-digit', month: '2-digit', year: 'numeric' });

const formatNumber = value => numberFormatter.format(value);

function formatShare(fraction) {
  const percent = Math.round(fraction * 1000) / 10;
  return `${percent.toLocaleString('ru-RU', { maximumFractionDigits: 1 })}%`;
}

function formatVolume(kg) {
  if (kg >= 1000) {
    const tonnes = Math.round((kg / 1000) * 10) / 10;
    return `${tonnes.toLocaleString('ru-RU', { maximumFractionDigits: 1 })} т`;
  }
  return `${formatNumber(Math.round(kg))} кг`;
}

function formatAverage(value) {
  return (Math.round(value * 10) / 10).toLocaleString('ru-RU', { maximumFractionDigits: 1 });
}

function exerciseShares(items) {
  const groups = new Map();

  for (const set of items) {
    const group = groups.get(set.exerciseId) ?? {
      title: lookup('exercises', set.exerciseId)?.title ?? 'Упражнение',
      count: 0,
    };
    group.count += 1;
    groups.set(set.exerciseId, group);
  }

  return [...groups.values()]
    .sort((a, b) => b.count - a.count || a.title.localeCompare(b.title, 'ru'));
}

function donutMarkup(groups, total, caption, ariaLabel) {
  const gap = groups.length > 1 ? 2 : 0;
  let offset = 0;

  const slices = groups.map((group, index) => {
    const length = (group.count / total) * DONUT_CIRCUMFERENCE;
    const visible = Math.max(length - gap, 0.5);
    const circle = `<circle class="donut-slice" data-slice="${index}"
      cx="60" cy="60" r="${DONUT_RADIUS}"
      stroke-dasharray="${visible} ${DONUT_CIRCUMFERENCE - visible}"
      stroke-dashoffset="${-offset}"
      style="stroke: ${chartColor(index)}"></circle>`;
    offset += length;
    return circle;
  }).join('');

  return `<div class="donut" role="img" aria-label="${escapeHtml(ariaLabel)}">
    <svg viewBox="0 0 120 120" aria-hidden="true">
      <circle class="donut-track" cx="60" cy="60" r="${DONUT_RADIUS}"></circle>
      ${slices}
    </svg>
    <div class="donut-center" aria-hidden="true">
      <span class="donut-total">${total}</span>
      <span class="donut-caption">${caption}</span>
    </div>
  </div>`;
}

function bindSliceHover(container) {
  const clear = () => {
    container.classList.remove('is-hovering');
    $$('.donut-slice, .legend-item', container).forEach(element => element.classList.remove('is-active'));
  };

  for (const element of $$('[data-slice]', container)) {
    const activate = () => {
      clear();
      container.classList.add('is-hovering');
      for (const match of $$(`[data-slice="${element.dataset.slice}"]`, container)) {
        match.classList.add('is-active');
      }
    };

    element.addEventListener('mouseenter', activate);
    element.addEventListener('mouseleave', clear);
  }
}

function renderWorkoutChart(items) {
  const container = $('#workoutChart');
  const groups = exerciseShares(items);
  const total = items.length;

  if (!total) {
    container.hidden = true;
    container.innerHTML = '';
    return;
  }

  const legend = groups.map((group, index) => {
    const share = formatShare(group.count / total);
    return `<li class="legend-item" data-slice="${index}">
      <span class="legend-dot" style="background: ${chartColor(index)}"></span>
      <span class="legend-name">${escapeHtml(group.title)}</span>
      <span class="legend-value">${group.count} подх. · ${share}</span>
    </li>`;
  }).join('');

  const summary = groups
    .map(group => `${group.title} — ${formatShare(group.count / total)}`)
    .join(', ');

  container.innerHTML = `
    <div class="chart-head">
      <h2>Состав тренировки</h2>
      <p class="chart-sub">Доля упражнений по количеству подходов</p>
    </div>
    <div class="chart-body">
      ${donutMarkup(groups, total, plural(total, ['подход', 'подхода', 'подходов']), `Доли упражнений: ${summary}`)}
      <ul class="chart-legend">${legend}</ul>
    </div>`;
  container.hidden = false;

  bindSliceHover(container);
}

const views = {
  workouts: {
    title: 'Тренировки',
    hint: 'История тренировок. Откройте тренировку, чтобы добавлять подходы.',
    addLabel: 'Добавить тренировку',
    empty: 'Тренировок пока нет.',
    searchPlaceholder: 'Поиск…',
    columns: [
      {
        label: 'Тип тренировки',
        value: workout => lookup('workout-types', workout.workoutTypeId)?.title ?? '—',
      },
      { label: 'Дата и время', value: workout => formatDateTime(workout.dateTime) },
    ],
    sort: (a, b) => new Date(b.dateTime) - new Date(a.dateTime),
    search: workout => [
      lookup('workout-types', workout.workoutTypeId)?.title,
      formatDateTime(workout.dateTime),
    ].join(' '),
    itemLabel: workout => workoutLabel(workout),
    fields: [
      { name: 'dateTime', label: 'Дата и время', type: 'datetime-local', required: true },
      {
        name: 'workoutTypeId',
        label: 'Тип тренировки',
        type: 'select',
        required: true,
        hint: 'Сначала добавьте тип тренировки.',
        options: () => sortedOptions('workout-types', item => item.title),
      },
    ],
  },

  exercises: {
    title: 'Упражнения',
    hint: 'Библиотека упражнений и их целевые группы мышц.',
    addLabel: 'Добавить упражнение',
    empty: 'Упражнений пока нет.',
    searchPlaceholder: 'Поиск…',
    columns: [
      { label: 'Упражнение', value: exercise => exercise.title },
      {
        label: 'Группа мышц',
        value: exercise => lookup('target-muscles', exercise.targetMuscleId)?.title ?? '—',
      },
    ],
    search: exercise => [
      exercise.title,
      lookup('target-muscles', exercise.targetMuscleId)?.title,
    ].join(' '),
    itemLabel: exercise => exercise.title,
    fields: [
      { name: 'title', label: 'Название', type: 'text', required: true, maxLength: 200 },
      {
        name: 'targetMuscleId',
        label: 'Группа мышц',
        type: 'select',
        required: true,
        hint: 'Сначала добавьте группу мышц.',
        options: () => sortedOptions('target-muscles', item => item.title),
      },
    ],
  },

  'target-muscles': {
    title: 'Группы мышц',
    hint: 'Справочник целевых мышечных групп.',
    addLabel: 'Добавить группу',
    empty: 'Групп мышц пока нет.',
    searchPlaceholder: 'Поиск…',
    columns: [{ label: 'Название', value: item => item.title }],
    search: item => item.title,
    itemLabel: item => item.title,
    fields: [{ name: 'title', label: 'Название', type: 'text', required: true, maxLength: 200 }],
  },

  'workout-types': {
    title: 'Типы тренировок',
    hint: 'Категории для организации тренировок.',
    addLabel: 'Добавить тип',
    empty: 'Типов тренировок пока нет.',
    searchPlaceholder: 'Поиск…',
    columns: [{ label: 'Название', value: item => item.title }],
    search: item => item.title,
    itemLabel: item => item.title,
    fields: [{ name: 'title', label: 'Название', type: 'text', required: true, maxLength: 200 }],
  },

  stats: {
    title: 'Статистика',
    hint: 'Сводка по тренировкам, нагрузке и упражнениям.',
  },

  about: {
    title: 'О проекте',
    hint: 'Инструкция: порядок заполнения и правила удаления записей.',
  },
};

const workingSet = {
  addLabel: 'Добавить подход',
  itemLabel: set => {
    const exercise = lookup('exercises', set.exerciseId)?.title ?? 'Подход';
    return `${exercise}: ${set.weightKg} кг × ${set.repetitions}`;
  },
  fields: [
    {
      name: 'exerciseId',
      label: 'Упражнение',
      type: 'select',
      required: true,
      hint: 'Сначала добавьте упражнение.',
      options: () => sortedOptions('exercises', item => item.title),
    },
    { name: 'weightKg', label: 'Вес, кг', type: 'number', min: 0, step: 'any', required: true },
    { name: 'repetitions', label: 'Повторы', type: 'number', min: 1, step: '1', required: true },
  ],
};

const viewFor = key => (key === 'working-sets' ? workingSet : views[key]);

class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.status = status;
  }
}

let csrfToken = null;

/**
 * The CSRF token is taken from the API response rather than read from
 * document.cookie: the cookie may be HttpOnly, may be shadowed by another
 * localhost application's cookie with a different path, or may be missing.
 * The value returned by /auth/csrf is exactly what the server expects.
 */
async function fetchCsrfToken() {
  let response;

  try {
    response = await fetch(`${API}/auth/csrf`, {
      headers: { Accept: 'application/json' },
    });
  } catch {
    throw new ApiError('Нет связи с сервером.', 0);
  }

  if (!response.ok) {
    throw new ApiError('Не удалось получить защитный токен.', response.status);
  }

  const body = await response.json();
  csrfToken = body.token;
  return csrfToken;
}

async function request(path, options = {}, retry = true) {
  const method = (options.method || 'GET').toUpperCase();
  const safe = ['GET', 'HEAD', 'OPTIONS'].includes(method);
  const token = safe ? null : csrfToken || (await fetchCsrfToken());
  let response;

  try {
    response = await fetch(`${API}${path}`, {
      ...options,
      headers: {
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(token ? { 'X-XSRF-TOKEN': token } : {}),
        ...(options.headers || {}),
      },
    });
  } catch {
    throw new ApiError('Нет связи с сервером.', 0);
  }

  // The token is rotated on login/logout, so recover transparently instead of
  // asking the user to reload the page.
  if (response.status === 403 && !safe && retry) {
    await fetchCsrfToken();
    return request(path, options, false);
  }

  if (response.status === 204) return null;

  const text = await response.text();
  let body = null;
  try {
    body = text ? JSON.parse(text) : null;
  } catch {
    body = text;
  }

  if (!response.ok) {
    const detail = body && typeof body === 'object'
      ? body.detail || body.message || body.error
      : body;

    if (response.status === 401 && !path.startsWith('/auth/')) {
      handleUnauthorized();
    }

    throw new ApiError(detail || `Ошибка ${response.status}`, response.status);
  }

  return body;
}

function errorMessage(error) {
  if (!(error instanceof ApiError)) return 'Что-то пошло не так.';
  if (error.status === 0) return 'Не удалось связаться с сервером.';
  if (error.status === 400) return 'Проверьте заполнение полей.';
  if (error.status === 401) return 'Требуется вход в аккаунт.';
  if (error.status === 403) return error.message || 'Действие отклонено.';
  if (error.status === 404) return 'Запись не найдена. Возможно, её уже удалили.';
  if (error.status === 409) return 'Нельзя удалить: запись используется.';
  return error.message;
}

function authErrorMessage(error) {
  if (!(error instanceof ApiError)) return 'Что-то пошло не так.';
  if (error.status === 0) return 'Не удалось связаться с сервером.';
  return error.message || 'Не удалось выполнить действие.';
}

function setStatus(kind, text) {
  $('#statusDot').className = `status-dot ${kind}`;
  $('#statusText').textContent = text;
}

function toast(message, type = 'success') {
  const element = document.createElement('div');
  element.className = `toast ${type}`;
  element.textContent = message;
  $('#toasts').append(element);

  setTimeout(() => {
    element.classList.add('leaving');
    setTimeout(() => element.remove(), 250);
  }, 3600);
}

function resetData() {
  for (const key of Object.keys(data)) data[key] = [];
  state.loaded = false;
  state.error = false;
  state.workoutId = null;
  state.search = '';
  state.rangeDays = 0;
  renderedScreen = '';
}

function setAuthMode(mode) {
  const login = mode === 'login';
  state.authMode = mode;

  $$('.auth-tab').forEach(tab => {
    const active = tab.dataset.authMode === mode;
    tab.classList.toggle('active', active);
    tab.setAttribute('aria-selected', String(active));
  });

  $('#rememberRow').hidden = !login;
  $('#authPassword').setAttribute('autocomplete', login ? 'current-password' : 'new-password');
  $('#authSubmit').textContent = login ? 'Войти' : 'Создать аккаунт';
  $('#authError').hidden = true;
}

function showAuth(mode = 'login') {
  state.user = null;
  $('#appView').hidden = true;
  $('#authView').hidden = false;
  setAuthMode(mode);
  requestAnimationFrame(() => $('#authUsername').focus());
}

function showApp() {
  $('#authView').hidden = true;
  $('#appView').hidden = false;
}

function handleUnauthorized() {
  if (!state.user) return;

  resetData();
  showAuth('login');
  toast('Сессия истекла. Войдите снова.', 'error');
}

async function submitAuth(event) {
  event.preventDefault();

  const error = $('#authError');
  const button = $('#authSubmit');
  const username = $('#authUsername').value.trim();
  const password = $('#authPassword').value;

  error.hidden = true;

  if (!username || !password) {
    error.textContent = 'Введите имя пользователя и пароль.';
    error.hidden = false;
    return;
  }

  if (state.authMode === 'register' && password.length < 8) {
    error.textContent = 'Пароль должен содержать минимум 8 символов.';
    error.hidden = false;
    return;
  }

  button.disabled = true;
  button.textContent = state.authMode === 'register' ? 'Создание…' : 'Вход…';

  try {
    if (state.authMode === 'register') {
      await request('/auth/register', {
        method: 'POST',
        body: JSON.stringify({ username, password }),
      });
      toast('Аккаунт создан.');
    }

    await request('/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: new URLSearchParams({
        username,
        password,
        'remember-me': $('#rememberMe').checked ? 'true' : 'false',
      }),
    });

    await fetchCsrfToken();

    const user = await request('/auth/me');
    state.user = user;
    $('#usernameLabel').textContent = user.username;
    $('#authForm').reset();
    showApp();
    await loadAll();
  } catch (error) {
    $('#authError').textContent = authErrorMessage(error);
    $('#authError').hidden = false;
  } finally {
    button.disabled = false;
    button.textContent = state.authMode === 'register' ? 'Создать аккаунт' : 'Войти';
  }
}

function openAccountDialog() {
  if (!state.user) return;

  const dialog = $('#accountDialog');
  $('#accountUsername').value = state.user.username;
  $('#accountCurrentPassword').value = '';
  $('#accountNewPassword').value = '';
  $('#accountError').hidden = true;
  $('#accountSave').disabled = false;

  dialog.showModal();
  requestAnimationFrame(() => $('#accountCurrentPassword').focus());
}

async function saveAccount(event) {
  event.preventDefault();

  if (!state.user) return;

  const error = $('#accountError');
  const button = $('#accountSave');
  const username = $('#accountUsername').value.trim();
  const currentPassword = $('#accountCurrentPassword').value;
  const newPassword = $('#accountNewPassword').value;

  error.hidden = true;

  if (!currentPassword) {
    error.textContent = 'Введите текущий пароль.';
    error.hidden = false;
    return;
  }

  if (username.length < 3) {
    error.textContent = 'Имя пользователя должно содержать минимум 3 символа.';
    error.hidden = false;
    return;
  }

  if (newPassword && newPassword.length < 8) {
    error.textContent = 'Новый пароль должен содержать минимум 8 символов.';
    error.hidden = false;
    return;
  }

  if (username === state.user.username && !newPassword) {
    $('#accountDialog').close();
    toast('Изменений нет.');
    return;
  }

  button.disabled = true;
  button.textContent = 'Сохранение…';

  try {
    const user = await request('/auth/account', {
      method: 'PUT',
      body: JSON.stringify({
        currentPassword,
        newUsername: username,
        newPassword: newPassword || null,
      }),
    });

    state.user = user;
    $('#usernameLabel').textContent = user.username;
    $('#accountDialog').close();
    toast('Аккаунт обновлён.');
  } catch (error) {
    $('#accountError').textContent = authErrorMessage(error);
    $('#accountError').hidden = false;
  } finally {
    button.disabled = false;
    button.textContent = 'Сохранить';
  }
}

async function logout() {
  try {
    await request('/auth/logout', { method: 'POST' });
  } catch (error) {
    if (!(error instanceof ApiError) || error.status !== 401) {
      toast(errorMessage(error), 'error');
    }
  }

  resetData();
  $('#usernameLabel').textContent = '';
  showAuth('login');

  try {
    await fetchCsrfToken();
  } catch {}
}

async function init() {
  try {
    await fetchCsrfToken();
    const user = await request('/auth/me');

    state.user = user;
    $('#usernameLabel').textContent = user.username;
    showApp();
    render();
    await loadAll();
  } catch (error) {
    showAuth('login');

    if (error instanceof ApiError && error.status !== 401) {
      $('#authError').textContent = errorMessage(error);
      $('#authError').hidden = false;
    }
  }
}

async function loadAll() {
  const refreshButton = $('#refresh');
  refreshButton.disabled = true;
  setStatus('loading', 'Обновление…');

  try {
    const entries = Object.entries(RESOURCES);
    const results = await Promise.allSettled(entries.map(([, path]) => request(path)));
    const failures = [];

    results.forEach((result, index) => {
      if (result.status === 'fulfilled') {
        data[entries[index][0]] = Array.isArray(result.value) ? result.value : [];
      } else {
        failures.push(result.reason);
      }
    });

    state.loaded = true;
    state.error = failures.length > 0;
    // Повторная загрузка (обновление, сохранение, удаление) проигрывает
    // появление заново, чтобы изменения были заметны.
    if (renderedScreen) state.revision += 1;
    setStatus(state.error ? 'error' : 'ok', state.error ? 'Нет связи с API' : 'Готово');
    render();

    if (failures.length) toast(errorMessage(failures[0]), 'error');
  } finally {
    refreshButton.disabled = false;
  }
}

function render() {
  if (state.workoutId) renderWorkout();
  else if (state.view === 'stats') renderStats();
  else if (state.view === 'about') renderAbout();
  else renderList();

  const key = screenKey();
  if (key !== renderedScreen) {
    renderedScreen = key;
    playEntrance();
  }
}

function screenKey() {
  if (state.workoutId) return `workout:${state.workoutId}:${state.revision}`;
  if (state.view === 'stats') return `stats:${state.rangeDays}:${state.revision}`;
  return `${state.view}:${state.revision}`;
}

function playEntrance() {
  const main = $('.main');
  if (!main) return;

  // Re-adding the class in the same frame would not restart the CSS animation,
  // so the element is forced to recompute its style in between.
  main.classList.remove('view-enter');
  void main.offsetWidth;
  main.classList.add('view-enter');
}

function updateTabs() {
  $$('.tab').forEach(tab => {
    const active = tab.dataset.view === state.view;
    tab.classList.toggle('active', active);
    if (active) tab.setAttribute('aria-current', 'page');
    else tab.removeAttribute('aria-current');
  });
}

function renderList() {
  const view = views[state.view];

  $('#backButton').hidden = true;
  $('#toolbar').hidden = false;
  $('#addButton').hidden = false;
  $('#workoutChart').hidden = true;
  $('#statsView').hidden = true;
  $('#aboutView').hidden = true;
  $('.table-wrap').hidden = false;
  $('#viewTitle').textContent = view.title;
  $('#viewHint').textContent = view.hint;
  $('#addButton').textContent = view.addLabel;
  $('#search').placeholder = view.searchPlaceholder;

  updateTabs();

  $('#tableHead').innerHTML = view.columns
    .map(column => `<th scope="col"${column.align ? ' class="right"' : ''}>${escapeHtml(column.label)}</th>`)
    .join('') + '<th scope="col" class="right"><span class="sr-only">Действия</span></th>';

  let items = [...data[state.view]];
  if (view.sort) items.sort(view.sort);

  const total = items.length;
  const query = state.search.trim().toLowerCase();
  if (query) {
    items = items.filter(item => String(view.search(item)).toLowerCase().includes(query));
  }

  $('#count').textContent = !state.loaded
    ? ''
    : query
      ? `${items.length} из ${total}`
      : `${total} ${plural(total, ['запись', 'записи', 'записей'])}`;

  $('#tableBody').innerHTML = items.map(item => rowMarkup(view, item)).join('');
  $('#table').hidden = items.length === 0;
  $('#empty').hidden = items.length > 0;
  $('#empty').textContent = !state.loaded
    ? 'Загрузка…'
    : state.error && total === 0
      ? 'Не удалось загрузить данные. Попробуйте обновить.'
      : query
        ? 'Ничего не найдено.'
        : view.empty;
}

function renderWorkout() {
  const workout = lookup('workouts', state.workoutId);

  $('#backButton').hidden = false;
  $('#toolbar').hidden = true;
  $('#addButton').hidden = !workout;
  $('#addButton').textContent = 'Добавить подход';
  $('#statsView').hidden = true;
  $('#aboutView').hidden = true;
  $('.table-wrap').hidden = false;
  updateTabs();

  if (!workout) {
    if (state.loaded) {
      state.workoutId = null;
      history.replaceState(null, '', `#${state.view}`);
      renderList();
      return;
    }

    $('#viewTitle').textContent = 'Тренировка';
    $('#viewHint').textContent = 'Загрузка…';
    $('#workoutChart').hidden = true;
    $('#tableBody').innerHTML = '';
    $('#table').hidden = true;
    $('#empty').hidden = false;
    $('#empty').textContent = 'Загрузка…';
    return;
  }

  const type = lookup('workout-types', workout.workoutTypeId)?.title ?? 'Тренировка';
  const items = data['working-sets']
    .filter(set => set.workoutId === state.workoutId)
    .sort((a, b) => new Date(a.created) - new Date(b.created));

  $('#viewTitle').textContent = type;
  $('#viewHint').textContent = formatDateTime(workout.dateTime);

  renderWorkoutChart(items);

  const columns = [
    { label: 'Упражнение', value: set => lookup('exercises', set.exerciseId)?.title ?? '—' },
    { label: 'Вес, кг', value: set => set.weightKg, align: 'right' },
    { label: 'Повторы', value: set => set.repetitions, align: 'right' },
  ];

  $('#tableHead').innerHTML = columns
    .map(column => `<th scope="col"${column.align ? ' class="right"' : ''}>${escapeHtml(column.label)}</th>`)
    .join('') + '<th scope="col" class="right"><span class="sr-only">Действия</span></th>';

  $('#tableBody').innerHTML = items.map(item => rowMarkup({ columns }, item)).join('');
  $('#table').hidden = items.length === 0;
  $('#empty').hidden = items.length > 0;
  $('#empty').textContent = 'В этой тренировке пока нет подходов. Добавьте первый.';
}

function startOfWeek(date) {
  const value = new Date(date);
  value.setHours(0, 0, 0, 0);
  value.setDate(value.getDate() - ((value.getDay() + 6) % 7));
  return value;
}

function collectStats() {
  const now = Date.now();
  const cutoff = state.rangeDays ? now - state.rangeDays * 86400000 : null;
  // A period is a window that ends now: dates from the future must not pass the
  // filter, otherwise a single mistyped year makes every period look like "Всё время".
  const inRange = workout => {
    if (!cutoff) return true;
    const time = new Date(workout.dateTime).getTime();
    return time >= cutoff && time <= now;
  };
  const workouts = [...data.workouts]
    .filter(inRange)
    .sort((a, b) => new Date(a.dateTime) - new Date(b.dateTime));
  const workoutIds = new Set(workouts.map(workout => workout.id));
  const sets = data['working-sets'].filter(set => workoutIds.has(set.workoutId));
  const setVolume = set => (set.weightKg || 0) * (set.repetitions || 0);

  const repetitions = sets.reduce((sum, set) => sum + (set.repetitions || 0), 0);
  const volume = sets.reduce((sum, set) => sum + setVolume(set), 0);

  const weekly = new Map();
  for (const workout of workouts) {
    const key = startOfWeek(new Date(workout.dateTime)).getTime();
    weekly.set(key, (weekly.get(key) ?? 0) + 1);
  }

  const weeks = [];
  if (weekly.size) {
    const last = Math.max(...weekly.keys());
    const cursor = new Date(Math.min(...weekly.keys()));
    while (cursor.getTime() <= last) {
      weeks.push({ date: new Date(cursor), count: weekly.get(cursor.getTime()) ?? 0 });
      cursor.setDate(cursor.getDate() + 7);
    }
  }

  const exerciseMap = new Map();
  const muscleMap = new Map();
  for (const set of sets) {
    const exercise = lookup('exercises', set.exerciseId);
    const exerciseEntry = exerciseMap.get(set.exerciseId) ?? {
      title: exercise?.title ?? 'Упражнение',
      count: 0,
      volume: 0,
    };
    exerciseEntry.count += 1;
    exerciseEntry.volume += setVolume(set);
    exerciseMap.set(set.exerciseId, exerciseEntry);

    const muscle = exercise ? lookup('target-muscles', exercise.targetMuscleId) : null;
    const muscleKey = muscle?.id ?? 'unknown';
    const muscleEntry = muscleMap.get(muscleKey) ?? {
      title: muscle?.title ?? 'Без группы',
      count: 0,
    };
    muscleEntry.count += 1;
    muscleMap.set(muscleKey, muscleEntry);
  }

  const exercises = [...exerciseMap.values()]
    .sort((a, b) => b.count - a.count || b.volume - a.volume);
  const muscles = [...muscleMap.values()]
    .sort((a, b) => b.count - a.count || a.title.localeCompare(b.title, 'ru'));

  const typeMap = new Map();
  for (const workout of workouts) {
    const type = lookup('workout-types', workout.workoutTypeId);
    const typeKey = type?.id ?? 'unknown';
    const entry = typeMap.get(typeKey) ?? { title: type?.title ?? 'Без типа', count: 0 };
    entry.count += 1;
    typeMap.set(typeKey, entry);
  }

  const types = [...typeMap.values()]
    .sort((a, b) => b.count - a.count || a.title.localeCompare(b.title, 'ru'));

  return { workouts, sets, weeks, exercises, muscles, types, repetitions, volume };
}

function statCard(label, value, caption) {
  return `<div class="stat-card">
    <span class="stat-label">${escapeHtml(label)}</span>
    <strong class="stat-value">${escapeHtml(value)}</strong>
    <span class="stat-caption">${escapeHtml(caption)}</span>
  </div>`;
}

function renderStats() {
  const view = views.stats;

  $('#backButton').hidden = true;
  $('#toolbar').hidden = true;
  $('#addButton').hidden = true;
  $('#workoutChart').hidden = true;
  $('#statsView').hidden = false;
  $('#aboutView').hidden = true;
  $('.table-wrap').hidden = true;
  $('#viewTitle').textContent = view.title;
  $('#viewHint').textContent = view.hint;
  updateTabs();

  for (const button of $$('[data-range]')) {
    const active = Number(button.dataset.range) === state.rangeDays;
    button.classList.toggle('active', active);
    button.setAttribute('aria-pressed', String(active));
  }

  const body = $('#statsBody');
  const note = $('#statsNote');

  if (!state.loaded) {
    note.textContent = '';
    body.innerHTML = '<p class="empty stats-empty">Загрузка…</p>';
    return;
  }

  const stats = collectStats();
  const workoutCount = stats.workouts.length;

  if (!workoutCount) {
    note.textContent = '';
    body.innerHTML = `<p class="empty stats-empty">${state.rangeDays ? 'За этот период нет тренировок.' : 'Пока нет тренировок.'}</p>`;
    return;
  }

  const setCount = stats.sets.length;
  const weekCount = stats.weeks.length || 1;
  const first = stats.workouts[0].dateTime;
  const last = stats.workouts[workoutCount - 1].dateTime;
  note.textContent = `${monthYearFormatter.format(new Date(first))} — ${monthYearFormatter.format(new Date(last))}`;

  const cards = [
    statCard('Тренировок', formatNumber(workoutCount), `${formatAverage(workoutCount / weekCount)} в неделю`),
    statCard('Подходов', formatNumber(setCount), `${formatAverage(setCount / workoutCount)} за тренировку`),
    statCard('Повторений', formatNumber(stats.repetitions), `${formatAverage(setCount ? stats.repetitions / setCount : 0)} за подход`),
    statCard('Объём', formatVolume(stats.volume), 'суммарно поднято'),
  ].join('');

  const maxWeek = Math.max(...stats.weeks.map(week => week.count), 1);
  const labelStep = Math.max(1, Math.ceil(stats.weeks.length / 9));
  const barMax = stats.weeks.length <= 6 ? 56 : stats.weeks.length <= 10 ? 44 : 34;
  const weekBars = stats.weeks.map((week, index) => {
    const height = week.count ? Math.max((week.count / maxWeek) * 100, 6) : 0;
    const label = shortDateFormatter.format(week.date);
    const showLabel = index === 0 || index === stats.weeks.length - 1 || index % labelStep === 0;
    const title = `${label} — ${week.count} ${plural(week.count, ['тренировка', 'тренировки', 'тренировок'])}`;

    return `<div class="week-col" role="listitem" aria-label="${escapeHtml(title)}" title="${escapeHtml(title)}">
      <div class="week-plot">
        <span class="week-value">${week.count || ''}</span>
        <div class="week-bar" style="height: ${height}%"></div>
      </div>
      <span class="week-label">${showLabel ? label : ''}</span>
    </div>`;
  }).join('');

  const topExercises = stats.exercises.slice(0, 8);
  const maxSets = Math.max(...topExercises.map(exercise => exercise.count), 1);
  const exerciseRows = topExercises.map((exercise, index) => {
    const share = formatShare(exercise.count / setCount);
    const title = `${exercise.count} ${plural(exercise.count, ['подход', 'подхода', 'подходов'])} · ${formatVolume(exercise.volume)}`;

    return `<li class="rank-row" title="${escapeHtml(title)}">
      <span class="rank-name">${escapeHtml(exercise.title)}</span>
      <span class="rank-value">${exercise.count} подх. · ${share}</span>
      <span class="rank-track">
        <span class="rank-fill" style="width: ${(exercise.count / maxSets) * 100}%; background: ${chartColor(index)}"></span>
      </span>
    </li>`;
  }).join('');

  const muscleLegend = stats.muscles.map((muscle, index) => `
    <li class="legend-item" data-slice="${index}">
      <span class="legend-dot" style="background: ${chartColor(index)}"></span>
      <span class="legend-name">${escapeHtml(muscle.title)}</span>
      <span class="legend-value">${muscle.count}</span>
    </li>`).join('');
  const muscleRows = Math.max(1, Math.ceil(stats.muscles.length / 2));

  const muscleSummary = stats.muscles
    .map((muscle, index) => `${muscle.title} — ${formatShare(muscle.count / setCount)}`)
    .join(', ');

  const typeSegments = stats.types.map((type, index) => {
    const title = `${type.title}: ${type.count} ${plural(type.count, ['тренировка', 'тренировки', 'тренировок'])}`;
    return `<span class="stack-seg" style="width: ${(type.count / workoutCount) * 100}%; background: ${chartColor(index)}" title="${escapeHtml(title)}"></span>`;
  }).join('');

  const typeLegend = stats.types.map((type, index) => `
    <span class="stack-item">
      <span class="legend-dot" style="background: ${chartColor(index)}"></span>
      <span>${escapeHtml(type.title)}</span>
      <span class="stack-count">${type.count} · ${formatShare(type.count / workoutCount)}</span>
    </span>`).join('');

  const typeSummary = stats.types
    .map(type => `${type.title} — ${type.count}`)
    .join(', ');

  body.innerHTML = `
    <div class="stats-cards">${cards}</div>
    <div class="stats-grid">
      <section class="stats-card wide">
        <div class="stats-card-head">
          <h2>Активность по неделям</h2>
          <p>Количество тренировок в неделю</p>
        </div>
        <div class="week-chart" role="list" aria-label="Тренировки по неделям" style="--bar-max: ${barMax}px">${weekBars}</div>
      </section>

      <section class="stats-card">
        <div class="stats-card-head">
          <h2>Топ упражнений</h2>
          <p>По количеству подходов</p>
        </div>
        <ul class="rank-list">${exerciseRows}</ul>
      </section>

      <section class="stats-card slice-hover" id="muscleCard">
        <div class="stats-card-head">
          <h2>Группы мышц</h2>
          <p>Доля подходов по целевым группам</p>
        </div>
        <div class="muscle-body">
          ${donutMarkup(stats.muscles, setCount, plural(setCount, ['подход', 'подхода', 'подходов']), `Доли групп мышц: ${muscleSummary}`)}
          <ul class="legend-grid" style="grid-template-rows: repeat(${muscleRows}, auto)">${muscleLegend}</ul>
        </div>
      </section>

      <section class="stats-card wide">
        <div class="stats-card-head">
          <h2>Тренировки по типам</h2>
          <p>Распределение тренировок по категориям</p>
        </div>
        <div class="stack-bar" role="img" aria-label="Тренировки по типам: ${escapeHtml(typeSummary)}">${typeSegments}</div>
        <div class="stack-legend">${typeLegend}</div>
      </section>
    </div>`;

  bindSliceHover($('#muscleCard'));
}

function renderAbout() {
  const view = views.about;

  $('#backButton').hidden = true;
  $('#toolbar').hidden = true;
  $('#addButton').hidden = true;
  $('#workoutChart').hidden = true;
  $('#statsView').hidden = true;
  $('#aboutView').hidden = false;
  $('.table-wrap').hidden = true;
  $('#viewTitle').textContent = view.title;
  $('#viewHint').textContent = view.hint;
  updateTabs();
}

function rowMarkup(view, item) {
  const cells = view.columns
    .map(column => `<td${column.align ? ' class="right"' : ''}>${escapeHtml(column.value(item))}</td>`)
    .join('');

  const openable = state.view === 'workouts' && !state.workoutId;
  const actions = [
    `<button type="button" class="link" data-edit="${escapeHtml(item.id)}">Изменить</button>`,
    `<button type="button" class="link danger" data-delete="${escapeHtml(item.id)}">Удалить</button>`,
  ].join('');

  return `<tr${openable ? ` data-open="${escapeHtml(item.id)}" tabindex="0"` : ''}>
    ${cells}
    <td class="right">
      <div class="row-actions">${actions}</div>
    </td>
  </tr>`;
}

function fieldMarkup(field, value) {
  const id = `field-${field.name}`;

  if (field.type === 'select') {
    const options = field.options();
    const selected = options.find(option => option.value === value);
    const listId = `${id}-list`;
    const placeholder = options.length ? 'Выберите или начните вводить…' : 'Справочник пуст';

    return `<div class="field">
      <label for="${id}">${escapeHtml(field.label)}</label>
      <div class="combo" data-combo="${field.name}">
        <input type="text" id="${id}" class="combo-input" role="combobox"
          value="${escapeHtml(selected?.label ?? '')}" placeholder="${placeholder}"
          autocomplete="off" spellcheck="false"
          aria-expanded="false" aria-autocomplete="list" aria-controls="${listId}"
          aria-required="${field.required ? 'true' : 'false'}"${options.length ? '' : ' disabled'}>
        <input type="hidden" name="${field.name}" value="${escapeHtml(selected?.value ?? '')}">
        <ul class="combo-list" id="${listId}" role="listbox" hidden></ul>
      </div>
      ${options.length ? '' : `<p class="field-note">${escapeHtml(field.hint || 'Справочник пуст.')}</p>`}
    </div>`;
  }

  const inputValue = field.type === 'datetime-local' ? toLocalInput(value) : value ?? '';
  const attributes = [
    `type="${field.type}"`,
    `id="${id}"`,
    `name="${field.name}"`,
    `value="${escapeHtml(inputValue)}"`,
    field.required ? 'required' : '',
    field.maxLength ? `maxlength="${field.maxLength}"` : '',
    field.min !== undefined ? `min="${field.min}"` : '',
    field.step ? `step="${field.step}"` : '',
  ].filter(Boolean).join(' ');

  return `<div class="field">
    <label for="${id}">${escapeHtml(field.label)}</label>
    <input ${attributes}>
  </div>`;
}

function initCombo(wrapper, options) {
  const input = $('.combo-input', wrapper);
  const hidden = $('input[type="hidden"]', wrapper);
  const list = $('.combo-list', wrapper);
  let filtered = [];
  let active = -1;
  let dirty = false;

  const labelFor = value => options.find(option => option.value === value)?.label ?? '';

  const close = () => {
    list.hidden = true;
    input.setAttribute('aria-expanded', 'false');
    input.removeAttribute('aria-activedescendant');
    active = -1;
  };

  const highlight = index => {
    active = index;
    const items = $$('.combo-option', list);
    items.forEach((item, itemIndex) => {
      item.classList.toggle('active', itemIndex === index);
      item.setAttribute('aria-selected', String(itemIndex === index));
    });

    if (items[index]) {
      input.setAttribute('aria-activedescendant', items[index].id);
      items[index].scrollIntoView({ block: 'nearest' });
    } else {
      input.removeAttribute('aria-activedescendant');
    }
  };

  const render = query => {
    const needle = query.trim().toLowerCase();
    filtered = options
      .filter(option => option.label.toLowerCase().includes(needle))
      .sort((a, b) => Number(!a.label.toLowerCase().startsWith(needle)) - Number(!b.label.toLowerCase().startsWith(needle)));

    list.innerHTML = filtered.length
      ? filtered.map((option, index) => `<li class="combo-option" id="${list.id}-${index}" role="option" aria-selected="false" data-index="${index}">${escapeHtml(option.label)}</li>`).join('')
      : '<li class="combo-empty">Ничего не найдено</li>';

    list.hidden = false;
    input.setAttribute('aria-expanded', 'true');
    highlight(filtered.length ? 0 : -1);
  };

  const choose = index => {
    const option = filtered[index];
    if (!option) return;

    hidden.value = option.value;
    input.value = option.label;
    wrapper.classList.remove('invalid');
    input.removeAttribute('aria-invalid');
    dirty = false;
    close();
  };

  input.addEventListener('focus', () => {
    dirty = false;
    if (input.value) input.select();
  });

  input.addEventListener('click', () => {
    if (list.hidden) render('');
  });

  input.addEventListener('input', () => {
    if (!dirty && hidden.value) {
      const label = labelFor(hidden.value);
      if (input.value.length > label.length && input.value.startsWith(label)) {
        input.value = input.value.slice(label.length);
      }
    }

    dirty = true;
    hidden.value = '';
    render(input.value);
  });

  input.addEventListener('keydown', event => {
    if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
      event.preventDefault();

      if (list.hidden) {
        render(dirty ? input.value : '');
        if (event.key === 'ArrowUp' && filtered.length) highlight(filtered.length - 1);
        return;
      }

      if (!filtered.length) return;
      const step = event.key === 'ArrowDown' ? 1 : -1;
      highlight((active + step + filtered.length) % filtered.length);
      return;
    }

    if (event.key === 'Enter') {
      event.preventDefault();

      if (list.hidden) {
        render(dirty ? input.value : '');
        return;
      }

      choose(active >= 0 ? active : 0);
      return;
    }

    if (event.key === 'Escape' && !list.hidden) {
      event.preventDefault();
      event.stopPropagation();
      close();
    }
  });

  input.addEventListener('blur', () => {
    close();
    input.value = hidden.value ? labelFor(hidden.value) : '';
    dirty = false;
  });

  list.addEventListener('mousedown', event => event.preventDefault());

  list.addEventListener('click', event => {
    const option = event.target.closest('.combo-option');
    if (option) choose(Number(option.dataset.index));
  });
}

const entityDialog = $('#entityDialog');
const confirmDialog = $('#confirmDialog');

function openEntityDialog(key, id = null, preset = {}) {
  const view = viewFor(key);
  const item = id ? data[key].find(entry => entry.id === id) : null;
  const defaults = item ?? (key === 'working-sets' && preset.workoutId ? lastSetForWorkout(preset.workoutId) : null);
  const fields = view.fields.filter(field => !(field.name in preset));

  state.editing = { key, id, preset };
  $('#entityDialogTitle').textContent = id ? 'Изменить запись' : view.addLabel;
  $('#formFields').innerHTML = fields
    .map(field => fieldMarkup(field, defaults ? defaults[field.name] : undefined))
    .join('');

  for (const field of fields) {
    if (field.type !== 'select') continue;
    const wrapper = $(`[data-combo="${field.name}"]`, $('#formFields'));
    if (wrapper) initCombo(wrapper, field.options());
  }

  $('#formError').hidden = true;
  $('#saveButton').disabled = false;
  $('#saveButton').textContent = id ? 'Сохранить' : 'Добавить';

  entityDialog.showModal();
  requestAnimationFrame(() => $('#formFields input:not([type="hidden"])')?.focus());
}

function openConfirmDialog(key, id) {
  const view = viewFor(key);
  const item = data[key].find(entry => entry.id === id);
  if (!item) return;

  state.deleting = { key, id };
  $('#confirmText').textContent = `Удалить «${view.itemLabel(item)}»? Действие нельзя отменить.`;
  $('#confirmError').hidden = true;
  $('#confirmDelete').disabled = false;

  confirmDialog.showModal();
}

function setView(key, updateHash = true) {
  if (!views[key]) return;

  state.view = key;
  state.workoutId = null;
  state.search = '';
  $('#search').value = '';
  if (updateHash) history.replaceState(null, '', `#${key}`);
  render();
}

function openWorkout(id) {
  if (!lookup('workouts', id)) return;

  state.workoutId = id;
  history.pushState(null, '', `#workouts/${id}`);
  window.scrollTo(0, 0);
  render();
}

$('#authForm').addEventListener('submit', submitAuth);
$('#accountForm').addEventListener('submit', saveAccount);
$('#accountButton').addEventListener('click', openAccountDialog);
$('#logoutButton').addEventListener('click', logout);

$('#entityForm').addEventListener('submit', async event => {
  event.preventDefault();
  if (!state.editing || $('#saveButton').disabled) return;

  const { key, id, preset = {} } = state.editing;
  const view = viewFor(key);
  const formData = new FormData(event.currentTarget);

  for (const field of view.fields) {
    if (field.name in preset) continue;
    if (field.type !== 'select' || !field.required) continue;
    if (String(formData.get(field.name) || '').trim()) continue;

    const wrapper = $(`[data-combo="${field.name}"]`, $('#formFields'));
    const input = wrapper?.querySelector('.combo-input');
    wrapper?.classList.add('invalid');
    input?.setAttribute('aria-invalid', 'true');
    input?.focus();
    $('#formError').textContent = `Выберите значение в поле «${field.label}».`;
    $('#formError').hidden = false;
    return;
  }

  const payload = { ...preset };

  for (const field of view.fields) {
    if (field.name in preset) continue;
    const raw = formData.get(field.name);
    if (field.type === 'number') payload[field.name] = Number(raw);
    else if (field.type === 'datetime-local') payload[field.name] = new Date(String(raw)).toISOString();
    else payload[field.name] = String(raw).trim();
  }

  const saveButton = $('#saveButton');
  saveButton.disabled = true;
  saveButton.textContent = 'Сохранение…';

  try {
    await request(`${RESOURCES[key]}${id ? `/${id}` : ''}`, {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(payload),
    });
    entityDialog.close();
    toast(id ? 'Изменения сохранены.' : 'Запись добавлена.');
    await loadAll();
  } catch (error) {
    $('#formError').textContent = errorMessage(error);
    $('#formError').hidden = false;
  } finally {
    saveButton.disabled = false;
    saveButton.textContent = id ? 'Сохранить' : 'Добавить';
  }
});

$('#confirmDelete').addEventListener('click', async () => {
  if (!state.deleting) return;

  const { key, id } = state.deleting;
  const button = $('#confirmDelete');
  button.disabled = true;
  button.textContent = 'Удаление…';

  try {
    await request(`${RESOURCES[key]}/${id}`, { method: 'DELETE' });
    confirmDialog.close();
    toast('Запись удалена.');
    await loadAll();
  } catch (error) {
    $('#confirmError').textContent = errorMessage(error);
    $('#confirmError').hidden = false;
  } finally {
    button.disabled = false;
    button.textContent = 'Удалить';
  }
});

$('#search').addEventListener('input', event => {
  state.search = event.target.value;
  render();
});

$('#refresh').addEventListener('click', loadAll);

$('#addButton').addEventListener('click', () => {
  if (state.workoutId) openEntityDialog('working-sets', null, { workoutId: state.workoutId });
  else openEntityDialog(state.view);
});

$('#backButton').addEventListener('click', () => {
  state.workoutId = null;
  history.replaceState(null, '', `#${state.view}`);
  render();
});

document.addEventListener('keydown', event => {
  if (event.key !== 'Enter' && event.key !== ' ') return;
  const row = event.target.closest('tr[data-open]');
  if (!row || event.target.closest('button')) return;
  event.preventDefault();
  openWorkout(row.dataset.open);
});

document.addEventListener('click', event => {
  const authTab = event.target.closest('[data-auth-mode]');
  if (authTab) {
    setAuthMode(authTab.dataset.authMode);
    return;
  }

  const range = event.target.closest('[data-range]');
  if (range) {
    state.rangeDays = Number(range.dataset.range);
    render();
    return;
  }

  const tab = event.target.closest('[data-view]');
  if (tab) {
    setView(tab.dataset.view);
    return;
  }

  const edit = event.target.closest('[data-edit]');
  if (edit) {
    openEntityDialog(
      state.workoutId ? 'working-sets' : state.view,
      edit.dataset.edit,
      state.workoutId ? { workoutId: state.workoutId } : {},
    );
    return;
  }

  const remove = event.target.closest('[data-delete]');
  if (remove) {
    openConfirmDialog(state.workoutId ? 'working-sets' : state.view, remove.dataset.delete);
    return;
  }

  const open = event.target.closest('[data-open]');
  if (open) {
    openWorkout(open.dataset.open);
    return;
  }

  if (event.target.closest('[data-close]')) {
    entityDialog.close();
    confirmDialog.close();
    $('#accountDialog').close();
  }
});

for (const dialog of [entityDialog, confirmDialog, $('#accountDialog')]) {
  dialog.addEventListener('click', event => {
    if (event.target === dialog) dialog.close();
  });
}

const themeToggles = $$('[data-theme-toggle]');

function applyTheme(theme) {
  document.documentElement.dataset.theme = theme;
  const label = theme === 'dark' ? 'Светлая тема' : 'Тёмная тема';

  for (const toggle of themeToggles) {
    toggle.setAttribute('aria-label', label);
    toggle.title = label;
  }
}

applyTheme(document.documentElement.dataset.theme === 'dark' ? 'dark' : 'light');

for (const toggle of themeToggles) {
  toggle.addEventListener('click', () => {
    const theme = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
    applyTheme(theme);
    try {
      localStorage.setItem('trackfit-theme', theme);
    } catch {}
  });
}

function parseHash() {
  const [key, id] = location.hash.slice(1).split('/');
  return { key, id };
}

window.addEventListener('hashchange', () => {
  const { key, id } = parseHash();
  if (!views[key]) return;

  if (id && key === 'workouts' && lookup('workouts', id)) {
    state.view = key;
    state.workoutId = id;
    window.scrollTo(0, 0);
    render();
    return;
  }

  if (key !== state.view || state.workoutId) setView(key, false);
});

const initial = parseHash();
const startView = views[initial.key] ? initial.key : 'workouts';
state.view = startView;
state.workoutId = startView === 'workouts' && initial.id ? initial.id : null;
if (initial.key !== startView) history.replaceState(null, '', `#${startView}`);
render();
init();
