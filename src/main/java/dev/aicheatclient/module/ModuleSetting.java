package dev.aicheatclient.module;

import java.util.List;
import java.util.Locale;

public final class ModuleSetting {
    public enum Type { SLIDER, TOGGLE, MODE }

    private final String id;
    private final String label;
    private final String description;
    private final Type type;
    private final double min;
    private final double max;
    private final double step;
    private final List<String> modes;
    private double numberValue;
    private boolean toggleValue;
    private int modeIndex;

    private ModuleSetting(String id, String label, String description, Type type,
                          double numberValue, double min, double max, double step,
                          boolean toggleValue, List<String> modes) {
        this.id = id;
        this.label = label;
        this.description = description;
        this.type = type;
        this.numberValue = numberValue;
        this.min = min;
        this.max = max;
        this.step = step;
        this.toggleValue = toggleValue;
        this.modes = modes == null ? List.of() : List.copyOf(modes);
    }

    public static ModuleSetting slider(String id, String label, String description,
                                       double value, double min, double max, double step) {
        return new ModuleSetting(id, label, description, Type.SLIDER,
                value, min, max, step, false, List.of());
    }

    public static ModuleSetting toggle(String id, String label, String description, boolean value) {
        return new ModuleSetting(id, label, description, Type.TOGGLE,
                0, 0, 0, 0, value, List.of());
    }

    public static ModuleSetting mode(String id, String label, String description,
                                      String value, String... modes) {
        List<String> values = List.of(modes);
        int selected = Math.max(0, values.indexOf(value));
        ModuleSetting setting = new ModuleSetting(id, label, description, Type.MODE,
                0, 0, 0, 0, false, values);
        setting.modeIndex = selected;
        return setting;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getDescription() { return description; }
    public Type getType() { return type; }
    public double getNumber() { return numberValue; }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }
    public void setNumber(double value) {
        if (type != Type.SLIDER || !Double.isFinite(value)) return;
        double clamped = Math.max(min, Math.min(max, value));
        numberValue = step <= 0 ? clamped : min + Math.round((clamped - min) / step) * step;
        numberValue = Math.max(min, Math.min(max, numberValue));
    }
    public boolean getBoolean() { return toggleValue; }
    public String getMode() {
        return modes.isEmpty() ? "" : modes.get(Math.min(modeIndex, modes.size() - 1));
    }

    public String getDisplayValue() {
        return switch (type) {
            case SLIDER -> {
                if (Math.abs(numberValue - Math.rint(numberValue)) < 0.0001) {
                    yield Integer.toString((int) Math.rint(numberValue));
                }
                yield String.format(Locale.ROOT, "%.1f", numberValue);
            }
            case TOGGLE -> toggleValue ? "ON" : "OFF";
            case MODE -> getMode();
        };
    }

    public void adjust(int direction) {
        if (direction == 0) return;
        if (type == Type.TOGGLE) {
            toggleValue = !toggleValue;
        } else if (type == Type.MODE && !modes.isEmpty()) {
            modeIndex = Math.floorMod(modeIndex + direction, modes.size());
        } else if (type == Type.SLIDER) {
            numberValue = Math.max(min, Math.min(max,
                    Math.round((numberValue + step * direction) / step) * step));
        }
    }

    public String serialize() {
        return switch (type) {
            case SLIDER -> Double.toString(numberValue);
            case TOGGLE -> Boolean.toString(toggleValue);
            case MODE -> getMode();
        };
    }

    public void load(String value) {
        if (value == null) return;
        try {
            switch (type) {
                case SLIDER -> {
                    double parsed = Double.parseDouble(value);
                    if (Double.isFinite(parsed)) {
                        numberValue = Math.max(min, Math.min(max, parsed));
                    }
                }
                case TOGGLE -> {
                    if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
                        toggleValue = Boolean.parseBoolean(value);
                    }
                }
                case MODE -> {
                    int index = modes.indexOf(value);
                    if (index >= 0) modeIndex = index;
                }
            }
        } catch (NumberFormatException ignored) {
            // Keep the safe default when a config value is malformed.
        }
    }
}
