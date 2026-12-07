package fr.esgi.clean.code.backend.application.port.out;

import fr.esgi.clean.code.backend.domain.card.OwnerId;

@FunctionalInterface
public interface CurrentUserProvider {

    OwnerId currentUser();
}
