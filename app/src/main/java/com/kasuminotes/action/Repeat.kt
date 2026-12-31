package com.kasuminotes.action

import com.kasuminotes.R
import com.kasuminotes.data.SkillAction

fun SkillAction.getRepeat(): D {
    var desc: D = D.Format(
        R.string.action_repeat_duration1_seconds2_iteration3_count4,
        arrayOf(
            D.Text(actionValue3.toNumStr()).style(primary = true, bold = true),
            D.Text(actionValue1.toNumStr()).style(primary = true, bold = true),
            D.Text(actionValue2.toNumStr()).style(primary = true, bold = true),
            D.Text((actionValue3 / actionValue1).toInt().toString()).style(primary = true, bold = true)
        )
    )

    if (actionDetail3 == 1) {
        desc = desc.append(D.Format(
            R.string.action_repeat_interrupt_by_received_damage_target1,
            arrayOf(getTarget(depend))
        ))
    }

    return  desc
}
