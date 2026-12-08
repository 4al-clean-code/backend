package fr.esgi.clean.code.backend.infrastructure.adapter.out.auth;

import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.domain.card.OwnerId;

public class FixedUserProvider implements CurrentUserProvider {

    @Override
    public OwnerId currentUser() {
        return OwnerId.ANONYMOUS;
    }
}
