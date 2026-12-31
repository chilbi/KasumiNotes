package com.kasuminotes.action

import com.kasuminotes.R
import com.kasuminotes.data.Property
import com.kasuminotes.data.SkillAction
import com.kasuminotes.data.SkillEffect
import kotlin.math.roundToLong

fun SkillAction.getStatus(skillLevel: Int, actions: List<SkillAction>, property: Property?): D {
    val arr = getStatusArray(skillLevel, actions, property)
    val contentDesc = arr[0]!!
    val timeDesc = D.Format(R.string.action_time1, arrayOf(arr[1]!!))
    val constDesc = arr[2]
    var desc: D = if (constDesc == null) {
        D.Join(arrayOf(contentDesc, timeDesc))
    } else {
        D.Join(arrayOf(contentDesc, timeDesc, constDesc))
    }
    desc = if (actionType == 115) {
        val content = D.Format(
            if (isStatusUp()) R.string.give_up_amount_content1
            else R.string.give_down_amount_content1,
            arrayOf(getStatusContent(actionDetail1 / 10))
        ).style(underline = true)
        val formula = D.Format(R.string.formula_m1, arrayOf(
            D.Format(R.string.count_state1, arrayOf(getMarkContent(actionDetail2)))
        )).style(primary = true)
        D.Join(arrayOf(
            desc,
            D.Format(
                R.string.action_multiply_content1_formula2,
                arrayOf(content, formula)
            ),
            D.Format(R.string.full_stop)
        ))
    }
    else desc
    if (actionValue7 == 2.0) {
        desc = desc.append(D.Format(R.string.action_undispellable))
    }
    return desc
}

fun SkillAction.isStatusPercent(percentNum: Int): Boolean {
    var detail1 = actionDetail1
    if (detail1 > 1000) {
        detail1 -= 1000
    }
    var isPercent = percentNum != 1
    detail1 /= 10
    if (detail1 >= 11 && detail1 !in arrayOf(13, 20, 21)) {
        isPercent = true
    }
    return isPercent
}

fun SkillAction.isStatusUp(value: Int = actionDetail1): Boolean {
    var detail1 = value
    if (detail1 > 1000) {
        detail1 -= 1000
    }
    var isUp = detail1 % 10 == 0
    detail1 /= 10
    if (detail1 in 14..17) {
        isUp = !isUp
    }
    return isUp
}

/** arrayOf(contentDesc, timeDesc, constDesc) */
fun SkillAction.getStatusArray(skillLevel: Int, actions: List<SkillAction>, property: Property?): Array<D?> {
    // 不受技能影响
    var isConst = false
    var detail1 = actionDetail1
    if (detail1 > 1000) {
        detail1 -= 1000
        isConst = true
    }

    // 提升或下降
    var isUp = detail1 % 10 == 0
    // 是否受身
    var isReceived = false
    // 是否百分比
    var isPercent = actionValue1 != 1.0

    detail1 /= 10
    // 受身
    if (detail1 in 14..17) {
        isUp = !isUp
        isReceived = true
    }

    if (detail1 >= 11 && detail1 !in arrayOf(13, 20, 21)) {
        isPercent = true
    }

    var value2 = actionValue2
    var value3 = actionValue3
    if (detail1 in arrayOf(20, 21)) {
        value2 /= 100
        value3 /= 100
    }

    val formula = if (isPercent) {
        val percent = if (value3 == 0.0) {
            var str = "${value2.roundToLong()}%"// TODO 不确定的取整方式
            // 计算EX装备被动技能加的百分比数值
            if (isSelf()) {
                val index = getStatusIndex(detail1)
                if (property != null && index != null) {
                    str += if (isUp) "(+" else "(-"
                    str += "${(property[index] * value2 / 100).roundToLong()})"// TODO 不确定的取整方式
                }
            }
            D.Text(str).style(primary = true, bold = true)
        } else {
            getBaseLvFormula(value2, value3, skillLevel).append(D.Text("%").style(primary = true, bold = true))
        }
        if (actionValue1 == 3.0) {
            D.Format(R.string.content_current_value1, arrayOf(percent))
        } else if (detail1 < 5) {// 1-4为物魔攻防，估计只有这4项值加的百分比值是以初始值为基础的
            D.Format(R.string.content_initial_value1, arrayOf(percent))
        } else {
            percent
        }
    } else {
        getBaseLvFormula(value2, value3, skillLevel)
    }

    val content = getStatusContent(detail1).style(underline = true)

    val resId = if (isUp) {
        if (isReceived) {
            R.string.action_up_target1_received_content2_formula3
        } else {
            R.string.action_up_target1_content2_formula3
        }
    } else {
        if (isReceived) {
            R.string.action_down_target1_received_content2_formula3
        } else {
            R.string.action_down_target1_content2_formula3
        }
    }

    val time = if (actionDetail2 == 2) {
        val action = actions.find { action -> action.actionType == 17 && action.actionDetail1 == 9 }
        action?.actionValue3 ?: actionValue4
    } else {
        actionValue4
    }

    val contentDesc = D.Format(resId, arrayOf(getTarget(depend), content, formula))

    val timeDesc = D.Text(time.toNumStr()).style(primary = true, bold = true)

    val constDesc = if (isConst) {
        D.Format(
            if (isUp) R.string.action_const_up_content1 else R.string.action_const_down_content1,
            arrayOf(content)
        )
    } else {
        null
    }

    return arrayOf(contentDesc, timeDesc, constDesc)
}

fun SkillAction.getStatusEffect(skillLevel: Int): SkillEffect {
    // 不受技能影响
    var isConst = false
    var detail1 = actionDetail1
    if (detail1 > 1000) {
        detail1 -= 1000
        isConst = true
    }

    // 提升或下降
    var isUp = detail1 % 10 == 0
    // 是否百分比
    var isPercent = actionValue1 != 1.0

    detail1 /= 10
    // 受身
    if (detail1 in 14..17) {
        isUp = !isUp
    }

    if (detail1 >= 11 && detail1 !in arrayOf(13, 20, 21)) {
        isPercent = true
    }

    var value2 = actionValue2
    var value3 = actionValue3
    if (detail1 in arrayOf(20, 21)) {
        value2 /= 100
        value3 /= 100
    }

    val content = getStatusContent(detail1)
    val formula = value2 + value3 * skillLevel
    var label = if (isConst) content.insert(D.Format(R.string.effect_const)) else content
    if (!isUp) {
        label = label.append(D.Format(R.string.effect_down))
    }
    val value = if (isPercent) {
        D.Text("${formula.toNumStr()}%")
    } else {
        D.Text(formula.toNumStr())
    }
    val order = SkillEffect.status - detail1
    return SkillEffect(
        getTarget(null),
        label,
        value,
        actionValue4,
        0.5f,
        if (isConst) order * 10 else order
    )
}
