package htw.freiheit.studi.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

/**
 * Die Architekturregeln von studibackend als Tests.
 *
 * <p>ArchUnit liest den kompilierten Code (ohne Tests) und prueft die Abhaengigkeiten zwischen
 * den Klassen. Verletzt eine Aenderung eine Regel, wird der Build rot.
 */
// PMD erkennt die @ArchTest-Felder nicht als Testfaelle.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
@AnalyzeClasses(packages = "htw.freiheit.studi", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    // ------------------------------------------------------------ Schichten

    @ArchTest
    static final ArchRule LAYERS_ARE_RESPECTED = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Controller").definedBy("..controller..")
            .layer("Service").definedBy("..service..")
            .layer("Repository").definedBy("..repository..")
            .layer("Config").definedBy("..config..")
            .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
            .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller")
            .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service", "Config");

    @ArchTest
    static final ArchRule CONTROLLERS_DO_NOT_USE_ENTITIES = noClasses()
            .that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..entity..")
            .because("die API nur DTOs nach außen gibt");

    @ArchTest
    static final ArchRule SERVICES_DO_NOT_KNOW_HTTP = noClasses()
            .that().resideInAPackage("..service..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework.http..", "org.springframework.web..", "jakarta.servlet..")
            .because("die Geschäftslogik nichts von HTTP wissen soll (siehe Kapitel Exception Handling)");

    @ArchTest
    static final ArchRule ENTITIES_DO_NOT_KNOW_DTOS = noClasses()
            .that().resideInAPackage("..entity..")
            .should().dependOnClassesThat().resideInAPackage("..dto..");

    @ArchTest
    static final ArchRule NO_CYCLES_BETWEEN_PACKAGES = slices()
            .matching("htw.freiheit.studi.(*)..")
            .should().beFreeOfCycles();

    // ------------------------------------------------------------ Orte und Namen

    @ArchTest
    static final ArchRule REST_CONTROLLERS_LIVE_IN_CONTROLLER_PACKAGE = classes()
            .that().areAnnotatedWith(RestController.class)
            .should().resideInAPackage("..controller..")
            .andShould().haveSimpleNameEndingWith("Controller");

    @ArchTest
    static final ArchRule SERVICES_LIVE_IN_SERVICE_PACKAGE = classes()
            .that().areAnnotatedWith(Service.class)
            .should().resideInAPackage("..service..")
            .andShould().haveSimpleNameEndingWith("Service");

    @ArchTest
    static final ArchRule REPOSITORIES_ARE_INTERFACES = classes()
            .that().areAssignableTo(Repository.class)
            .should().beInterfaces()
            .andShould().resideInAPackage("..repository..");

    @ArchTest
    static final ArchRule ENTITIES_LIVE_IN_ENTITY_PACKAGE = classes()
            .that().areAnnotatedWith(Entity.class)
            .should().resideInAPackage("..entity..");

    // ------------------------------------------------------------ allgemeine Regeln

    @ArchTest
    static final ArchRule NO_FIELD_INJECTION = GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

    @ArchTest
    static final ArchRule NO_SYSTEM_OUT = GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
}
