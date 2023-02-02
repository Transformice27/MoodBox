package me.jessyan.progressmanager;

public class Holder {

    private Holder() {
    }

    private static class SingleTonHolder {
        private static final Holder INSTANCE = new Holder();
    }

    public static Holder get() {
        return SingleTonHolder.INSTANCE;
    }
}
