package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.InvalidTagException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TagTest {

    @Test
    void acceptsAndTrimsValidTag() {
        Tag tag = new Tag("  backend  ");
        assertThat(tag.value()).isEqualTo("backend");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void rejectsNullEmptyOrBlankTag(String invalidTag) {
        assertThatThrownBy(() -> new Tag(invalidTag))
                .isInstanceOf(InvalidTagException.class);
    }
}
