package dev.omatheusmesmo.katas.agiledt.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
        packages = "dev.omatheusmesmo.katas.agiledt",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ModularArchitectureTest {

    @ArchTest
    static final ArchRule modulesShouldBeFreeOfCycles =
            slices().matching("dev.omatheusmesmo.katas.agiledt.(*)..")
                    .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule domainShouldNotDependOnFrameworks =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(
                            "io.quarkus..",
                            "jakarta.ws.rs..",
                            "jakarta.enterprise..",
                            "jakarta.persistence..",
                            "jakarta.transaction..",
                            "org.hibernate..",
                            "io.quarkus.hibernate.."
                    );

    @ArchTest
    static final ArchRule authoringShouldNotDependOnOtherModules =
            noClasses().that().resideInAPackage("..authoring..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..review..", "..catalog..", "..beta..", "..legacy..");

    @ArchTest
    static final ArchRule reviewShouldOnlyDependOnAuthoring =
            noClasses().that().resideInAPackage("..review..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..catalog..", "..beta..", "..legacy..");

    @ArchTest
    static final ArchRule betaShouldOnlyDependOnAuthoring =
            noClasses().that().resideInAPackage("..beta..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..review..", "..catalog..", "..legacy..");

    @ArchTest
    static final ArchRule catalogShouldNotDependOnAuthoringReviewOrLegacy =
            noClasses().that().resideInAPackage("..catalog..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..authoring..", "..review..", "..legacy..");

    @ArchTest
    static final ArchRule legacyInternalsMustBeIsolated =
            noClasses().that().resideOutsideOfPackage("..legacy..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..legacy.internal..");
}
