package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.InvalidModulePathException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ModulePathTest {

    @Test
    void acceptsAndTrimsValidModulePath() {
        ModulePath modulePath = new ModulePath("  src/order/OrderService.ts  ");
        assertThat(modulePath.value()).isEqualTo("src/order/OrderService.ts");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void rejectsNullEmptyOrBlankModulePath(String invalidPath) {
        assertThatThrownBy(() -> new ModulePath(invalidPath))
                .isInstanceOf(InvalidModulePathException.class);
    }
}
