package com.kasuminotes.action

import com.kasuminotes.R
import com.kasuminotes.data.SkillAction
import com.kasuminotes.data.SkillEffect
import kotlin.math.absoluteValue

fun SkillAction.getReconcile(): D {
    return D.Format(
        R.string.action_reconcile_target1_time2,
        arrayOf(
            getTarget(depend),
            D.Text(actionValue1.toNumStr()).style(primary = true, bold = true)
        )
    )
}

fun SkillAction.getReconcileEffect(): SkillEffect {
    return SkillEffect(
        getTarget(null),
        D.Format(R.string.effect_give_state),
        D.Format(R.string.effect_reconcile),
        actionValue1,
        1f,
        SkillEffect.reconcile
    )
}
