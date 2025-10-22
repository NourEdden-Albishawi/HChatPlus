package dev.al3mid3x.hchatplus.config;

import java.util.List;

public class AutoMessageEntry {

    private long timeInSeconds;
    private boolean repeat;
    private List<String> message;

    public long getTimeInSeconds() { return timeInSeconds; }
    public boolean isRepeat() { return repeat; }
    public List<String> getMessage() { return message; }

    public void setTimeInSeconds(long timeInSeconds) { this.timeInSeconds = timeInSeconds; }
    public void setRepeat(boolean repeat) { this.repeat = repeat; }
    public void setMessage(List<String> message) { this.message = message; }
}