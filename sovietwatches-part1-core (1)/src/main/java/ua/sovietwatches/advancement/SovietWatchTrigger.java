package ua.sovietwatches.advancement;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.advancements.ICriterionTrigger;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.advancements.critereon.AbstractCriterionInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import ua.sovietwatches.SovietWatchesMod;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class SovietWatchTrigger implements ICriterionTrigger<SovietWatchTrigger.Instance> {
    private static final ResourceLocation ID = new ResourceLocation(SovietWatchesMod.MODID, "watch_event");
    private final Map<PlayerAdvancements, Listeners> listeners = Maps.newHashMap();

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancementsIn, Listener<Instance> listener) {
        Listeners list = listeners.computeIfAbsent(playerAdvancementsIn, Listeners::new);
        list.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancementsIn, Listener<Instance> listener) {
        Listeners list = listeners.get(playerAdvancementsIn);
        if (list != null) {
            list.remove(listener);
            if (list.isEmpty()) {
                listeners.remove(playerAdvancementsIn);
            }
        }
    }

    @Override
    public void removeAllListeners(PlayerAdvancements playerAdvancementsIn) {
        listeners.remove(playerAdvancementsIn);
    }

    @Override
    public Instance deserializeInstance(JsonObject json, JsonDeserializationContext context) {
        String eventName = JsonUtils.getString(json, "event", "");
        return new Instance(eventName);
    }

    public void trigger(EntityPlayerMP player, String eventName) {
        Listeners list = listeners.get(player.getAdvancements());
        if (list != null) {
            list.trigger(eventName);
        }
    }

    public static class Instance extends AbstractCriterionInstance {
        private final String eventName;

        public Instance(String eventName) {
            super(ID);
            this.eventName = eventName;
        }

        public boolean test(String event) {
            return this.eventName.equals(event);
        }
    }

    static class Listeners {
        private final PlayerAdvancements playerAdvancements;
        private final Set<Listener<Instance>> listeners = Sets.newHashSet();

        Listeners(PlayerAdvancements playerAdvancements) {
            this.playerAdvancements = playerAdvancements;
        }

        boolean isEmpty() {
            return listeners.isEmpty();
        }

        void add(Listener<Instance> listener) {
            listeners.add(listener);
        }

        void remove(Listener<Instance> listener) {
            listeners.remove(listener);
        }

        void trigger(String eventName) {
            List<Listener<Instance>> triggered = null;
            for (Listener<Instance> listener : listeners) {
                if (listener.getCriterionInstance().test(eventName)) {
                    if (triggered == null) {
                        triggered = Lists.newArrayList();
                    }
                    triggered.add(listener);
                }
            }
            if (triggered != null) {
                for (Listener<Instance> listener : triggered) {
                    listener.grantCriterion(this.playerAdvancements);
                }
            }
        }
    }
}
