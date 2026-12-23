package com.kasuminotes.action

import com.kasuminotes.R
import com.kasuminotes.data.Property
import com.kasuminotes.data.SkillAction
import com.kasuminotes.data.SkillEffect

fun SkillAction.getShieldCounter(skillLevel: Int, property: Property, actions: List<SkillAction>): D {
    val target = getTarget(depend)
    val detail2 = if (actionDetail2 == 6) {
        try {
            "6${actionId.toString().substring(0, 4)}".toInt()
        } catch (_: Throwable) {
            actionDetail2
        }
    } else {
        actionDetail2
    }
    val content = getMarkContent(detail2)
    val type = if (actionDetail1 == 5) D.Text("") else getDamageType(actionDetail1)
    val desc = if (actionValue3 > 1.0) {
        val add = D.Text(actionValue3.toNumStr()).style(primary = true, bold = true)
        D.Format(
            R.string.action_shield_counter_target1_content2_type3_add4,
            arrayOf(target, content, type, add)
        )
    } else {
        D.Format(
            R.string.action_shield_counter_target1_content2_type3,
            arrayOf(target, content, type)
        )
    }
    val damage = if (actionDetail3 != 0) {
        val damageAction = actions.find { action -> action.actionId == actionDetail3 }
        if (damageAction != null) {
            D.Format(R.string.action_shield_counter_damage1, arrayOf(
                damageAction.getDamage(skillLevel, property, D.Format(R.string.target_attacking_enemy))
            ))
        } else {
            D.Format(R.string.full_stop)
        }
    } else {
        if (actionValue1 != 0.0 || actionValue2 != 0.0) {
            D.Format(
                R.string.action_shield_counter_formula1,
                arrayOf(getBaseLvFormula(actionValue1, actionValue2, skillLevel))
            )
        } else {
            D.Format(R.string.full_stop)
        }
    }
    return D.Join(arrayOf(desc, damage))
}

fun SkillAction.getShieldCounterEffect(skillLevel: Int, actions: List<SkillAction>, processedActionIdSet: MutableSet<Int>): SkillEffect? {
    if (actionValue3 == 0.0) {
        return null
    }
    var atkRate = 0.0
    val shieldCounterDamage = if (actionDetail3 != 0) {
        val damageAction = actions.find { action -> action.actionId == actionDetail3 }
        if (damageAction != null) {
            processedActionIdSet.add(damageAction.actionId)
            atkRate = damageAction.actionValue3 + damageAction.actionValue4 * skillLevel
            damageAction.actionValue1 + damageAction.actionValue2 * skillLevel
        } else {
            0.0
        }
    } else {
        actionValue1 + actionValue2 * skillLevel
    }
    if (shieldCounterDamage == 0.0 && atkRate == 0.0) {
        return null
    }
    val damage = D.Text(if (atkRate == 0.0) shieldCounterDamage.toNumStr() else "")
    val detail2 = if (actionDetail2 == 6) {
        try {
            "6${actionId.toString().substring(0, 4)}".toInt()
        } catch (_: Throwable) {
            actionDetail2
        }
    } else {
        actionDetail2
    }
    val content = getMarkContent(detail2)
    return SkillEffect(
        getTarget(null),
        D.Format(R.string.effect_shield_counter_damage1_content2, arrayOf(damage, content)),
        D.Text(actionValue3.toNumStr()),
        actionValue3,
        1f,
        SkillEffect.shieldCounter
    )
}
