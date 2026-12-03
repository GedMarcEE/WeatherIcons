package com.jwebmp.plugins.weathericons.test;

import com.guicedee.client.services.config.*;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.PageConfiguratorAnnotations;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.weathericons.WeatherIcon;
import com.jwebmp.plugins.weathericons.WeatherIconsPageConfigurator;
import io.github.classgraph.ClassGraph;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.lang.module.ModuleFinder;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import static org.junit.jupiter.api.Assertions.*;

public class WeatherIconsScanTest {
    static {
        Module tests = WeatherIconsScanTest.class.getModule();
        tests.addUses(IGuiceScanModuleExclusions.class);
        tests.addUses(IGuiceScanJarExclusions.class);
        tests.addUses(IGuiceScanModuleInclusions.class);
        tests.addUses(IPageConfigurator.class);
    }

    @TempDir
    Path directory;

    private static final String MODULE = "com.jwebmp.plugins.weathericons";

    @Test
    void rendersTheSelectedConditionAndReplacesItWhenChanged() {
        var icon = new com.jwebmp.plugins.weathericons.WeatherIcons<>(WeatherIcon.day_sunny);
        assertTrue(icon.toTinyString().contains("wi-day-sunny"));
        icon.setIcon(WeatherIcon.day_cloudy);
        assertTrue(icon.getClasses().contains("wi-day-cloudy"));
        assertFalse(icon.getClasses().contains("wi-day-sunny"));
    }

    @Test
    void bothServiceRegistrationFormatsExcludeWeatherWithoutIncludingIt() throws Exception {
        assertEquals(
                Boolean.parseBoolean(System.getProperty("weather.expectedNamed", "true")),
                WeatherIcon.class.getModule().isNamed());
        var descriptor = ModuleFinder.of(Path.of(WeatherIcon.class
                        .getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI()))
                .find(MODULE)
                .orElseThrow()
                .descriptor();
        var services = descriptor.provides().stream()
                .map(java.lang.module.ModuleDescriptor.Provides::service)
                .toList();
        assertTrue(services.contains(IGuiceScanModuleExclusions.class.getName()));
        assertTrue(services.contains(IGuiceScanJarExclusions.class.getName()));
        assertFalse(services.contains(IGuiceScanModuleInclusions.class.getName()));
        assertEquals(Set.of(MODULE), weather(IGuiceScanModuleExclusions.class).excludeModules());
        assertTrue(ServiceLoader.load(IGuiceScanModuleInclusions.class).stream()
                .noneMatch(provider -> provider.type().getName().startsWith(MODULE + ".")));
        assertTrue(ServiceLoader.load(IPageConfigurator.class).stream()
                .anyMatch(provider -> provider.type() == WeatherIconsPageConfigurator.class));
    }

    @Test
    void classpathExclusionRetainsSimilarlyNamedApplications() throws Exception {
        Path plugin = jar("weather-icons-2.0.3-SNAPSHOT.jar", WeatherIcon.class);
        Path app = jar("weather-icons-demo-1.0.jar", WeatherIconsScanTest.class);
        try (var full = new ClassGraph()
                .enableClasspathEntries(plugin, app)
                .enableClassInfo()
                .scan(2)) {
            assertNotNull(full.getClassInfo(WeatherIcon.class.getName()));
        }
        try (var filtered = new ClassGraph()
                .enableClasspathEntries(plugin, app)
                .enableClassInfo()
                .rejectJars((String[])
                        weather(IGuiceScanJarExclusions.class).excludeJars().toArray(String[]::new))
                .scan(2)) {
            assertNull(filtered.getClassInfo(WeatherIcon.class.getName()));
            assertNotNull(filtered.getClassInfo(WeatherIconsScanTest.class.getName()));
        }
    }

    @Test
    void namedModuleIsNotScanned() {
        org.junit.jupiter.api.Assumptions.assumeTrue(
                WeatherIcon.class.getModule().isNamed());
        try (var full = new ClassGraph()
                .enableNonSystemModules()
                .acceptModules(MODULE)
                .enableClassInfo()
                .scan(2)) {
            assertNotNull(full.getClassInfo(WeatherIcon.class.getName()));
        }
        try (var filtered = new ClassGraph()
                .enableNonSystemModules()
                .acceptModules(MODULE)
                .enableClassInfo()
                .rejectModules(MODULE)
                .scan(2)) {
            assertNull(filtered.getClassInfo(WeatherIcon.class.getName()));
        }
    }

    @Test
    void excludedProviderRetainsItsNpmDependencyAndBothStylesheets() {
        assertEquals(
                1,
                PageConfiguratorAnnotations.unscanned(TsDependency.class, Set.of()).stream()
                        .filter(dep -> dep.value().equals("weathericons")
                                && dep.version().equals("^2.1.0"))
                        .count());
        var styles = PageConfiguratorAnnotations.unscanned(NgStyleSheet.class, Set.of()).stream()
                .map(NgStyleSheet::value)
                .filter(value -> value.startsWith("node_modules/weathericons/"))
                .toList();
        assertEquals(
                List.of(
                        "node_modules/weathericons/css/weather-icons.min.css",
                        "node_modules/weathericons/css/weather-icons-wind.min.css"),
                styles);
        assertTrue(
                PageConfiguratorAnnotations.unscanned(
                                NgStyleSheet.class, Set.of(WeatherIconsPageConfigurator.class.getName()))
                        .stream()
                        .noneMatch(style -> style.value().contains("weathericons/")));
    }

    private static <T> T weather(Class<T> service) {
        return ServiceLoader.load(service).stream()
                .filter(provider -> provider.type().getName().startsWith(MODULE + "."))
                .findFirst()
                .orElseThrow()
                .get();
    }

    private Path jar(String filename, Class<?> type) throws Exception {
        Path path = directory.resolve(filename);
        String resource = type.getName().replace('.', '/') + ".class";
        try (var jar = new JarOutputStream(Files.newOutputStream(path));
                var bytes = type.getResourceAsStream("/" + resource)) {
            jar.putNextEntry(new JarEntry(resource));
            jar.write(Objects.requireNonNull(bytes).readAllBytes());
            jar.closeEntry();
        }
        return path;
    }
}
