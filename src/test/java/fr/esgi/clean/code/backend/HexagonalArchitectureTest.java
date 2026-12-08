package fr.esgi.clean.code.backend;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

// Documentation found here : https://www.baeldung.com/java-archunit-intro

@AnalyzeClasses(packages = "fr.esgi.clean.code.backend", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String DOMAIN = "..backend.domain..";
    private static final String APPLICATION = "..backend.application..";
    private static final String INFRASTRUCTURE = "..backend.infrastructure..";

    @ArchTest
    static final ArchRule domain_depends_on_nothing_else =
            noClasses().that().resideInAPackage(DOMAIN)
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(APPLICATION, INFRASTRUCTURE, "org.springframework..", "jakarta..")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule application_does_not_depend_on_infrastructure =
            noClasses().that().resideInAPackage(APPLICATION)
                    .should().dependOnClassesThat().resideInAPackage(INFRASTRUCTURE)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule only_infrastructure_depends_on_frameworks =
            noClasses().that().resideOutsideOfPackage(INFRASTRUCTURE)
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "org.springdoc..", "io.swagger..", "jakarta..")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule rest_adapters_use_only_input_ports_from_application =
            noClasses().that().resideInAPackage("..backend.infrastructure.adapter.in.rest..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..backend.application.service..", "..backend.application.port.out..")
                    .allowEmptyShould(true);
}
