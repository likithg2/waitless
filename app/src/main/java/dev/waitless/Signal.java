package dev.waitless;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Signal {
    public enum Result { WAIT, CANDIDATE, EXPIRED }
    private static final Pattern MEET = Pattern.compile(
        "(?:^|\\s)https://meet\\.google\\.com/[a-z]{3}-[a-z]{4}-[a-z]{3}(?=$|[\\s?.,)])",
        Pattern.CASE_INSENSITIVE);

    private Signal() {}

    public static Result check(long now, long deadline, String source, String sender,
                               String pattern, String app, String title, String body) {
        if (now >= deadline) return Result.EXPIRED;
        if (!app.equals(source) || (!sender.isEmpty() && !title.equalsIgnoreCase(sender)))
            return Result.WAIT;
        boolean found = pattern.isEmpty() ? MEET.matcher(body).find()
            : body.toLowerCase(Locale.ROOT).contains(pattern.toLowerCase(Locale.ROOT));
        return found ? Result.CANDIDATE : Result.WAIT;
    }
}
