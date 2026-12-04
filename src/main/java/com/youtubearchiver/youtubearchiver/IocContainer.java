package com.youtubearchiver.youtubearchiver;

import java.util.HashMap;

public class IocContainer
{
    private static final HashMap<Class<?>, Object> injectables = new  HashMap<>();

    public static void Set(Class<?> injectableClass, Object injectable)
    {
        if (injectables.containsKey(injectableClass))
            throw new IllegalArgumentException("IocContainer already contains instance of:  " + injectableClass.getName());

        else if (!injectable.getClass().equals(injectableClass))
            throw new ClassCastException("Improper cast of the specified object:  " + injectableClass.getName());

        injectables.put(injectableClass, injectable);
    }
    public static <T> T Get(Class<T> injectableClass)
    {
        if (!injectables.containsKey(injectableClass))
            throw new IllegalArgumentException(injectableClass.getName() + " not found in IocContainer");

        else if (!injectables.get(injectableClass).getClass().equals(injectableClass))
            throw new ClassCastException("Improper cast of the specified object:  " + injectableClass.getName());

        return  (T)injectables.get(injectableClass);
    }
    public static boolean Has(Class<?> injectableClass)
    {
        return injectables.containsKey(injectableClass);
    }
}
