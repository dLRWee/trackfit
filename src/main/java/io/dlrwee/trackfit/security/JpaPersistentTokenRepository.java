package io.dlrwee.trackfit.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.web.authentication.rememberme.PersistentRememberMeToken;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Component
@RequiredArgsConstructor
@Transactional
public class JpaPersistentTokenRepository implements PersistentTokenRepository {

    private final PersistentLoginRepository repository;

    @Override
    public void createNewToken(PersistentRememberMeToken token) {
        repository.save(PersistentLogin.builder()
                .series(token.getSeries())
                .username(token.getUsername())
                .token(token.getTokenValue())
                .lastUsed(token.getDate().toInstant())
                .build());
    }

    @Override
    public void updateToken(String series, String tokenValue, Date lastUsed) {
        repository.findById(series).ifPresent(token -> {
            token.setToken(tokenValue);
            token.setLastUsed(lastUsed.toInstant());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public PersistentRememberMeToken getTokenForSeries(String seriesId) {
        return repository.findById(seriesId)
                .map(token -> new PersistentRememberMeToken(
                        token.getUsername(),
                        token.getSeries(),
                        token.getToken(),
                        Date.from(token.getLastUsed())
                ))
                .orElse(null);
    }

    @Override
    public void removeUserTokens(String username) {
        repository.deleteByUsername(username);
    }
}
