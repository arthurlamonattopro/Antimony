package org.embeddedt.antimony.api.options.structure;

public interface OptionStorage<T> {
    T getData();

    void save();
}
