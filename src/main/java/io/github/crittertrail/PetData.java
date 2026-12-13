package io.github.crittertrail;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/** The persisted pet fields are shared; only the vanilla storage API varies. */
interface PetData {
    interface Input {
        int intOr(String key, int fallback);
        long longOrZero(String key);
        @Nullable UUID uuidOrNull(String key);
    }

    interface Output {
        void putInt(String key, int value);
        void putLong(String key, long value);
        void putUuid(String key, UUID value);
    }
}
