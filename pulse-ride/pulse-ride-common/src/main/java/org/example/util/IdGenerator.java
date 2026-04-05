package org.example.util;

import com.github.f4b6a3.ulid.Ulid;
import com.github.f4b6a3.ulid.UlidCreator;

public class IdGenerator {
    public static String generateUniqueId() {
        Ulid ulid = UlidCreator.getUlid();
        return ulid.toString();
    }
}
