package org.embeddedt.antimony.impl.util.iterator;

public interface ByteIterator {
    boolean hasNext();

    int nextByteAsInt();
}
