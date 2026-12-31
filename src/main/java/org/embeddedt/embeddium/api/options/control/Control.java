package org.embeddedt.antimony.api.options.control;

import org.embeddedt.antimony.api.options.structure.Option;
import org.embeddedt.antimony.api.options.structure.OptionControlElement;
import org.embeddedt.antimony.api.math.Dim2i;

public interface Control<T> {
    Option<T> getOption();

    OptionControlElement<T> createElement(Dim2i dim);

    int getMaxWidth();
}
