package com.tomuli.core;

import java.util.List;

public interface IDWithList<T> {

    String getUUID();

    List<T> getList();
}
