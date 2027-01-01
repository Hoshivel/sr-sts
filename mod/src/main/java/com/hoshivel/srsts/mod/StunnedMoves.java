package com.hoshivel.srsts.mod;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.EnemyMoveInfo;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Stuns monsters for one turn. A stunned monster takes its turn with no move. Most monsters roll
 * the next one at the end of any turn, but some bosses choose it only inside the move they make:
 * those would stay stunned for the rest of the fight unless the interrupted move is given back.
 */
final class StunnedMoves {

    private static final byte NO_MOVE = -1;

    private static final class Interrupted {
        final String name;
        final EnemyMoveInfo move;

        Interrupted(String name, EnemyMoveInfo move) {
            this.name = name;
            this.move = move;
        }
    }

    private final Map<AbstractMonster, Interrupted> interrupted = new IdentityHashMap<AbstractMonster, Interrupted>();

    void stun(AbstractMonster monster) {
        EnemyMoveInfo move = currentMove(monster);
        if (move != null && move.nextMove != NO_MOVE) {
            interrupted.put(monster, new Interrupted(monster.moveName, move));
        }
        monster.setMove(NO_MOVE, AbstractMonster.Intent.STUN);
        monster.createIntent();
    }

    /** Called once the monsters have taken their turn. One that has a move by now keeps it. */
    void wakeAll() {
        for (Map.Entry<AbstractMonster, Interrupted> entry : interrupted.entrySet()) {
            AbstractMonster monster = entry.getKey();
            EnemyMoveInfo current = currentMove(monster);
            if (monster.isDeadOrEscaped() || current == null || current.nextMove != NO_MOVE) {
                continue;
            }
            // Not setMove: the move is already in the history that later rolls read.
            monster.moveName = entry.getValue().name;
            ReflectionHacks.setPrivate(monster, AbstractMonster.class, "move", entry.getValue().move);
            monster.createIntent();
        }
        interrupted.clear();
    }

    void clear() {
        interrupted.clear();
    }

    private static EnemyMoveInfo currentMove(AbstractMonster monster) {
        return (EnemyMoveInfo) ReflectionHacks.getPrivate(monster, AbstractMonster.class, "move");
    }
}
