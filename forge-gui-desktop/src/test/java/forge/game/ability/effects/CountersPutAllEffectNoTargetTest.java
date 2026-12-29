package forge.game.ability.effects;

import static org.testng.AssertJUnit.assertEquals;

import org.testng.annotations.Test;

import forge.ai.AITest;
import forge.game.Game;
import forge.game.ability.AbilityFactory;
import forge.game.ability.AbilityUtils;
import forge.game.card.Card;
import forge.game.card.CounterEnumType;
import forge.game.player.Player;
import forge.game.spellability.SpellAbility;

/**
 * Guards CountersPutAllEffect when Placer$ ThisTargetedPlayer resolves with no targeted player
 * (e.g., Shadrix Silverquill's third mode losing its target before resolution).
 */
public class CountersPutAllEffectNoTargetTest extends AITest {

    private static final String SHADRIX_COUNTERS_MODE =
            "DB$ PutCounterAll | ValidTgts$ Player | Placer$ ThisTargetedPlayer | TargetUnique$ True"
                    + " | ValidCards$ Creature.TargetedPlayerCtrl | CounterType$ P1P1 | CounterNum$ 1";

    @Test
    public void resolvesCleanlyWhenNoPlayerIsTargeted() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        final Card shadrix = addCard("Shadrix Silverquill", ai);
        final Card bear = addCard("Grizzly Bears", ai);
        game.getAction().checkStateEffects(true);

        final SpellAbility sa = AbilityFactory.getAbility(SHADRIX_COUNTERS_MODE, shadrix);
        sa.setActivatingPlayer(ai);

        AbilityUtils.resolve(sa);

        assertEquals(0, bear.getCounters(CounterEnumType.P1P1));
    }

    @Test
    public void putsCountersWhenPlayerIsTargeted() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        final Card shadrix = addCard("Shadrix Silverquill", ai);
        final Card bear = addCard("Grizzly Bears", ai);
        game.getAction().checkStateEffects(true);

        final SpellAbility sa = AbilityFactory.getAbility(SHADRIX_COUNTERS_MODE, shadrix);
        sa.setActivatingPlayer(ai);
        sa.getTargets().add(ai);

        AbilityUtils.resolve(sa);

        assertEquals(1, bear.getCounters(CounterEnumType.P1P1));
        assertEquals(1, shadrix.getCounters(CounterEnumType.P1P1));
    }
}
