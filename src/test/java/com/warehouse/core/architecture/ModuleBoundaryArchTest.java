package com.warehouse.core.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ModuleBoundaryArchTest {

	private static JavaClasses productionClasses;

	@BeforeAll
	static void importProductionCode() {
		productionClasses = new ClassFileImporter()
				.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
				.importPackages(ModularPackages.BASE);
	}

	@Test
	void internalPackagesAreNotVisibleOutsideTheirModule() {
		for (String module : ModularPackages.ALL_MODULES) {
			ArchRule rule = noClasses()
					.that().resideOutsideOfPackage(ModularPackages.moduleRoot(module))
					.should().dependOnClassesThat()
					.resideInAPackage(ModularPackages.internalPackage(module))
					.allowEmptyShould(true)
					.because("El paquete internal de '" + module + "' solo es accesible dentro del módulo");
			rule.check(productionClasses);
		}
	}

	@Test
	void sharedDoesNotDependOnBusinessModules() {
		String[] businessRoots = java.util.Arrays.stream(ModularPackages.BUSINESS_MODULES)
				.map(ModularPackages::moduleRoot)
				.toArray(String[]::new);

		ArchRule rule = noClasses()
				.that().resideInAPackage(ModularPackages.moduleRoot(ModularPackages.SHARED))
				.should().dependOnClassesThat().resideInAnyPackage(businessRoots)
				.allowEmptyShould(true)
				.because("shared es infraestructura transversal sin acoplamiento a módulos de negocio");
		rule.check(productionClasses);
	}

	@Test
	void webLayerMustNotDependOnInternalPackages() {
		for (String module : ModularPackages.ALL_MODULES) {
			ArchRule rule = noClasses()
					.that().resideInAPackage(ModularPackages.webPackage(module))
					.should().dependOnClassesThat()
					.resideInAPackage(ModularPackages.internalPackage(module))
					.allowEmptyShould(true)
					.because("La capa web de '" + module + "' no debe acceder a repositorios JPA (internal)");
			rule.check(productionClasses);
		}
	}

	@Test
	void crossModuleCommunicationMustNotUseForeignServiceLayer() {
		for (String targetModule : ModularPackages.BUSINESS_MODULES) {
			ArchRule rule = noClasses()
					.that().resideOutsideOfPackage(ModularPackages.moduleRoot(targetModule))
					.should().dependOnClassesThat()
					.resideInAPackage(ModularPackages.servicePackage(targetModule))
					.allowEmptyShould(true)
					.because("Otros módulos deben usar la fachada *Api de '" + targetModule
							+ "', no sus clases service");
			rule.check(productionClasses);
		}
	}
}