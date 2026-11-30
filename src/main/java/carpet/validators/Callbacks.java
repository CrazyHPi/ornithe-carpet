package carpet.validators;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.SettingsManager;
import net.minecraft.server.command.source.CommandSource;

import java.util.HashMap;
import java.util.Map;

public class Callbacks {

    @FunctionalInterface
    public interface RuleCallback<T> {
        void execute(CommandSource source, CarpetRule<?> rule, T value, String userInput);
    }

    private static final Map<String, RuleCallback<?>> ruleChangeHandler = new HashMap<>();
    private static final Map<String, RuleCallback<?>> ruleSetHandler = new HashMap<>();

    @SuppressWarnings("unchecked")
    private static <T> void observeRule(Map<String ,RuleCallback<?>> handler, CommandSource source, CarpetRule<T> rule, String userInput) {
        RuleCallback<T> callback = (RuleCallback<T>) handler.get(rule.name());
        if (callback != null) {
            callback.execute(source, rule, rule.value(), userInput);
        }
    }

    public static void registerObserver(SettingsManager sm) {
        sm.registerRuleObserver((source, changedRule, userInput) -> observeRule(ruleChangeHandler, source, changedRule, userInput));
        sm.registerRuleSetObserver(((source, changedRule, userInput) -> observeRule(ruleSetHandler, source, changedRule, userInput)));
    }

    static {

    }
}
