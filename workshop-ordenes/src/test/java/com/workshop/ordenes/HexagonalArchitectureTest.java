package com.workshop.ordenes;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Reglas de dependencia del hexagono. Pasan desde el principio: el trabajo es NO romperlas.
 * (Excepcion de la estructura del proyecto: application puede usar infrastructure.exception,
 * porque las excepciones de negocio viven en ese paquete.)
 */
@AnalyzeClasses(packages = "com.workshop.ordenes", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainNoDependeDeNadaDeAfuera = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..", "..infrastructure..", "com.workshop.ordenes.util..", "org.springframework..");

    @ArchTest
    static final ArchRule puertosSoloDependenDelDominio = noClasses().that().resideInAnyPackage(
                    "..application.input.port..", "..application.output.port..")
            .should().dependOnClassesThat().resideInAnyPackage("..application.service..", "..infrastructure..");

    @ArchTest
    static final ArchRule aplicacionNoDependeDeAdaptersNiDeSpringWeb = noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..infrastructure.input..", "..infrastructure.output..",
                    "org.springframework.web..", "org.springframework.http..");

    @ArchTest
    static final ArchRule adaptersDeEntradaSoloHablanConPuertosDeEntrada = noClasses().that().resideInAPackage("..infrastructure.input..")
            .should().dependOnClassesThat().resideInAnyPackage("..application.service..", "..application.output..");

    @ArchTest
    static final ArchRule adaptersDeSalidaNoDependenDeEntradaNiDeServicios = noClasses().that().resideInAPackage("..infrastructure.output..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure.input.adapter.scheduler..", "..application.service..");
}
