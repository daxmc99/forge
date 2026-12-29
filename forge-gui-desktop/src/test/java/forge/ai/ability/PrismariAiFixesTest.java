package forge.ai.ability;

import static org.testng.AssertJUnit.assertEquals;
import static org.testng.AssertJUnit.assertFalse;
import static org.testng.AssertJUnit.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import forge.ai.AITest;
import forge.ai.SpellApiToAi;
import forge.game.Game;
import forge.game.ability.AbilityFactory;
import forge.game.card.Card;
import forge.game.card.CounterEnumType;
import forge.game.phase.PhaseType;
import forge.game.player.Player;
import forge.game.spellability.SpellAbility;
import forge.game.zone.ZoneType;

/**
 * Unit tests for Prismari 80/20 AI fixes: CloneAi (Cursed Mirror), NothingAi (Throes of Chaos),
 * DamageAllAi (Volcanic Torrent), and TwoPilesAi (Abstract Performance).
 */
public class PrismariAiFixesTest extends AITest {

    @Test
    public void cursedMirrorDeclinesCopyingFatalZeroZeroCreature() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        final Player opp = game.getPlayers().get(0);
        fillLibrary(ai, 10);
        fillLibrary(opp, 10);

        final Card walker = addCard("Hangarback Walker", opp);
        walker.setCounters(CounterEnumType.P1P1, 3);
        final Card mirror = addCardToZone("Cursed Mirror", ai, ZoneType.Hand);
        final SpellAbility cast = mirror.getFirstSpellAbility();
        cast.setActivatingPlayer(ai);
        cast.setHostCard(game.getAction().moveToStack(mirror, cast));
        game.getStack().addAndUnfreeze(cast);
        game.getPhaseHandler().devModeSet(PhaseType.MAIN1, ai);
        game.getAction().checkStateEffects(true);

        playUntilStackClear(game);

        assertEquals(1, countCardsWithName(game, "Cursed Mirror", ZoneType.Battlefield));
        assertEquals(0, ai.getCardsIn(ZoneType.Graveyard).size());
    }

    @Test
    public void cursedMirrorCopiesViableCreatureOverFatalZeroZero() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        final Player opp = game.getPlayers().get(0);
        fillLibrary(ai, 10);
        fillLibrary(opp, 10);

        final Card walker = addCard("Hangarback Walker", opp);
        walker.setCounters(CounterEnumType.P1P1, 5);
        addCard("Grizzly Bears", opp);
        addCards("Mountain", 3, ai);
        addCardToZone("Cursed Mirror", ai, ZoneType.Hand);
        game.getPhaseHandler().devModeSet(PhaseType.MAIN1, ai);
        game.getAction().checkStateEffects(true);

        gameLoopUntilNextPhase(game);

        assertEquals(1, ai.getCreaturesInPlay().size());
        assertEquals("Grizzly Bears", ai.getCreaturesInPlay().getFirst().getName());
        assertEquals(0, ai.getCardsIn(ZoneType.Graveyard).size());
    }

    @Test
    public void throesOfChaosWillPlayWhenLibraryIsNonEmpty() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        fillLibrary(ai, 10);
        addCards("Mountain", 4, ai);
        final Card throes = addCardToZone("Throes of Chaos", ai, ZoneType.Hand);
        final SpellAbility sa = throes.getFirstSpellAbility();
        sa.setActivatingPlayer(ai);
        game.getPhaseHandler().devModeSet(PhaseType.MAIN1, ai);
        game.getAction().checkStateEffects(true);

        assertTrue(SpellApiToAi.Converter.get(sa).canPlayWithSubs(ai, sa).willingToPlay());
    }

    @Test
    public void throesOfChaosWillNotPlayWhenLibraryIsEmpty() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        addCards("Mountain", 4, ai);
        final Card throes = addCardToZone("Throes of Chaos", ai, ZoneType.Hand);
        final SpellAbility sa = throes.getFirstSpellAbility();
        sa.setActivatingPlayer(ai);
        game.getPhaseHandler().devModeSet(PhaseType.MAIN1, ai);
        game.getAction().checkStateEffects(true);

        assertFalse(SpellApiToAi.Converter.get(sa).canPlayWithSubs(ai, sa).willingToPlay());
    }

    @Test
    public void volcanicTorrentCountsSelfAndCascadeBeforeCasting() {
        final Game game = initAndCreateGame();
        final Player ai = game.getPlayers().get(1);
        final Player opp = game.getPlayers().get(0);
        fillLibrary(ai, 10);
        addCards("Grizzly Bears", 3, opp);
        addCards("Mountain", 5, ai);
        final Card torrent = addCardToZone("Volcanic Torrent", ai, ZoneType.Hand);
        final SpellAbility sa = torrent.getFirstSpellAbility();
        sa.setActivatingPlayer(ai);
        game.getPhaseHandler().devModeSet(PhaseType.MAIN1, ai);
        game.getAction().checkStateEffects(true);

        assertTrue(SpellApiToAi.Converter.get(sa).canPlayWithSubs(ai, sa).willingToPlay());
    }

    @Test
    public void twoPilesAiChoosesWeakestOpponent() {
        final Game game = initAndCreateThreePlayerGame();
        final Player opp1 = game.getPlayers().get(0);
        final Player ai = game.getPlayers().get(1);
        final Player opp2 = game.getPlayers().get(2);
        opp1.setLife(20, null);
        opp2.setLife(7, null);

        final Card card = addCardToZone("Abstract Performance", ai, ZoneType.Hand);
        final SpellAbility sa = AbilityFactory.getAbility(
                "DB$ TwoPiles | Zone$ Exile | Chooser$ Opponent", card);
        sa.setActivatingPlayer(ai);

        final TwoPilesAi twoPilesAi = new TwoPilesAi();
        final Player chosen = twoPilesAi.chooseSinglePlayer(ai, sa, List.of(opp1, opp2), null);
        assertEquals(opp2, chosen);
    }
}
