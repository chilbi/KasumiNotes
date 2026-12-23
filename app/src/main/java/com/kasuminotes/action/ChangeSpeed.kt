package com.kasuminotes.action

import com.kasuminotes.R
import com.kasuminotes.data.SkillAction
import com.kasuminotes.data.SkillEffect

fun SkillAction.getChangeSpeed(skillLevel: Int): D {
    val time = getBaseLvFormula(actionValue3, actionValue4, skillLevel)
    val content = getAbnormalContent(actionDetail1).style(underline = true)
    var abnormal: D = if (actionDetail1 == 1 || actionDetail1 == 2) {
        val formula = getBaseLvFormula(actionValue1 * 100, actionValue2 * 100, skillLevel)
            .append(D.Text("%").style(primary = true, bold = true))
        D.Format(
            R.string.action_speed_target1_formula2_time3,
            arrayOf(getTarget(depend), formula, time)
        )
    } else {
        D.Format(
            R.string.action_abnormal_target1_content2_time3,
            arrayOf(getTarget(depend), content, time)
        )
    }

    if (actionDetail2 == 2) {
        abnormal = abnormal.append(D.Format(
            R.string.action_abnormal_dispel_hp_ratio1_state2,
            arrayOf(
                D.Text("${actionValue6.toNumStr()}%").style(primary = true, bold = true),
                content
            )
        ))
    } else if (actionDetail2 == 1) {
        abnormal = abnormal.append(D.Format(
            R.string.action_abnormal_dispel_received_attack_state1,
            arrayOf(content)
        ))
    }

    return abnormal
}

fun SkillAction.getChangeSpeedEffect(skillLevel: Int): SkillEffect {
    return if (actionDetail1 == 1 || actionDetail1 == 2) {
        SkillEffect(
            getTarget(null),
            D.Format(R.string.effect_speed),
            D.Text("${((actionValue1 + actionValue2 * skillLevel) * 100).toNumStr()}%"),
            actionValue3 + actionValue4 * skillLevel,
            0.5f,
            SkillEffect.abnormal
        )
    } else {
        getUnknownEffect()
    }
}
