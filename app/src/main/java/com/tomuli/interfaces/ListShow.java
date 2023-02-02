package com.tomuli.interfaces;

import java.util.List;

public interface ListShow<Item> {

    List<Item> getList();

    String getNextUrl();
}
