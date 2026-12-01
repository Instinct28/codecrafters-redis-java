package Components;

import java.time.LocalDateTime;
import java.util.Locale;

public class Value {

    public String val;
    public LocalDateTime created;
    public LocalDateTime expiry;

    public Value(String val, LocalDateTime created, LocalDateTime expiry) {
        this.val = val;
        this.created = created;
        this.expiry = expiry;
    }

}
