package com.jwebmp.plugins.weathericons;

import com.jwebmp.core.base.ComponentHierarchyBase;
import com.jwebmp.core.base.html.Italic;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.base.interfaces.IIcon;

import jakarta.validation.constraints.NotNull;

/**
 * A weather icon italic
 *
 * @param <J>
 * 		Always this type
 */
@SuppressWarnings("MissingClassJavaDoc")
public class WeatherIcons<J extends WeatherIcons<J>> extends Italic<J>
        implements IIcon<com.jwebmp.core.base.interfaces.IComponentHierarchyBase<?, ?>, J> {
    /**
     * Field icon
     */
    private WeatherIcon icon;

    /**
     * Sets the weather icon
     *
     * @param text
     */
    public WeatherIcons(String text) {
        this();
        setText(text);
    }

    public WeatherIcons() {
        // No config needed
    }

    /**
     * Sets the give icon
     *
     * @param icon
     * 		The icon to apply
     */
    public WeatherIcons(WeatherIcon icon) {
        this();
        setIcon(icon);
    }

    /**
     * Returns this icon
     *
     * @return The weather icon
     */
    public WeatherIcon getIcon() {
        return icon;
    }

    /**
     * Sets the icon
     *
     * @param icon
     * 		The icon
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J setIcon(WeatherIcon icon) {
        if (this.icon != null) getClasses().remove(this.icon.toString());
        this.icon = icon;
        if (icon != null) {
            addClass("wi");
            addClass(icon);
        }
        return (J) this;
    }

    @Override
    public String getClassName() {
        return icon.toString();
    }

    @Override
    public IComponentHierarchyBase<?, ?> getIconComponent() {
        return this;
    }
}
