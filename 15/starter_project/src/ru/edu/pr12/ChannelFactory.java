package ru.edu.pr12;

public class ChannelFactory {
    public NotificationChannel get(ChannelType t) {
        return switch (t) {
            case EMAIL -> new EmailChannel();
            case SMS -> new SmsChannel();
            case INTERNAL -> new InternalChannel();
            case PUSH -> new PushChannel();
            case DISCORD -> new DiscordChannel();
        };
    }
}
