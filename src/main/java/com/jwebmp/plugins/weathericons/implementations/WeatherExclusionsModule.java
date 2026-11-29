package com.jwebmp.plugins.weathericons.implementations;

import com.guicedee.client.services.config.IGuiceScanModuleExclusions;
import com.guicedee.client.services.config.IGuiceScanJarExclusions;

import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

public class WeatherExclusionsModule
        implements IGuiceScanModuleExclusions<WeatherExclusionsModule>,
                IGuiceScanJarExclusions<WeatherExclusionsModule> {
    @Override
    public @NotNull Set<String> excludeModules() {
        return Set.of("com.jwebmp.plugins.weathericons");
    }

    @Override
    public @NotNull Set<String> excludeJars() {
        Set<String> jars = new HashSet<>();
        jars.add("weather-icons.jar");
        // Restrict versioned artifacts without excluding weather-icons-demo or other applications.
        for (int digit = 0; digit <= 9; digit++) jars.add("weather-icons-" + digit + "*.jar");
        return jars;
    }
}
