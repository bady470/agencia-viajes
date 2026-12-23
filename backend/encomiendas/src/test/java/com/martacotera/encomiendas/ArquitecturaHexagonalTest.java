package com.martacotera.encomiendas;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Regla de dependencia: infraestructura -> aplicacion -> puertos -> dominio. Ver CLAUDE.md. */
@AnalyzeClasses(packages = "com.martacotera.encomiendas", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaHexagonalTest {

    @ArchTest
    static final ArchRule dominio_solo_depende_de_java =
        noClasses().that().resideInAPackage("..dominio..")
            .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.martacotera.encomiendas.dominio..");

    @ArchTest
    static final ArchRule puertos_y_aplicacion_no_dependen_de_infraestructura =
        noClasses().that().resideInAnyPackage("..puertos..", "..aplicacion..")
            .should().dependOnClassesThat().resideInAPackage("..infraestructura..");

    @ArchTest
    static final ArchRule puertos_de_aplicacion_solo_usan_command_y_query =
        noClasses().that().resideInAPackage("..puertos..")
            .should().dependOnClassesThat(resideInAPackage("..aplicacion..")
                .and(not(simpleNameEndingWith("Command").or(simpleNameEndingWith("Query")))));

    @ArchTest
    static final ArchRule no_depende_de_otros_modulos =
        noClasses().should().dependOnClassesThat(
            resideInAPackage("com.martacotera..").and(resideOutsideOfPackage("com.martacotera.encomiendas..")));

    @ArchTest
    static final ArchRule los_puertos_son_interfaces_terminadas_en_port =
        classes().that().resideInAPackage("..puertos..")
            .should().beInterfaces().andShould().haveSimpleNameEndingWith("Port");

    @ArchTest
    static final ArchRule los_controller_viven_en_infraestructura_entrada =
        classes().that().haveSimpleNameEndingWith("Controller")
            .should().resideInAPackage("..infraestructura.entrada..");
}
