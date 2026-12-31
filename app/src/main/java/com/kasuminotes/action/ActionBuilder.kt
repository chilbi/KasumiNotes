package com.kasuminotes.action

import com.kasuminotes.R
import com.kasuminotes.data.Property
import com.kasuminotes.data.SkillAction
import com.kasuminotes.data.SkillEffect
import com.kasuminotes.data.SkillItem

class ActionBuilder(
    private val rawDepends: List<Int>,
    private val actions: List<SkillAction>,
    private val isExEquipPassive: Boolean
) {
    fun buildDescriptionList(skillLevel: Int, property: Property): List<D> {
        val originList = mutableListOf<D>()
        val willRemoveIndexList = mutableListOf<Int>()

        val isTriggerBeHarmed = actions.isNotEmpty() && actions[0].actionType == 17 && actions[0].actionDetail1 == 14
        actions.forEachIndexed { index, action ->
            val dependId = rawDepends[index]
            if (dependId != 0) {
                action.depend = actions.find { it.actionId == dependId }
            } else if (index != 0 && action.targetAssignment == 1 && isTriggerBeHarmed) {
                action.depend = actions[0]
            }
        }
        actions.forEach { action -> originList.add(action.getDescription(skillLevel, property)) }

        var exEquipPassive: D? = null
        val branchModify = ModifyDescription(skillLevel, rawDepends, actions)
        val ignoreProvocationModify = ModifyDescription(skillLevel, rawDepends, actions)
        val giveValueModifyList = mutableListOf<Pair<Int, Int>>()
        val totalCriticalModifyList = mutableListOf<Pair<Int, Int>>()
        val hitCountModifyList = mutableListOf<Pair<Int, Int>>()

        actions.forEachIndexed { index, action ->
            if (action.depend != null && !action.checkDependChain(action.depend!!)) {
                willRemoveIndexList.add(index)
            }
            /** [getTargetFocus],94 [getUnknown] */
            else if (action.actionType in arrayOf(7, 94)) {
                willRemoveIndexList.add(index)
            }
            /** [getSustainDamage] */
            else if (action.actionType == 18 && action.actionValue1 == 0.0) {
                val modifyIndex = rawDepends.indexOfFirst { it == action.actionId }
                if (modifyIndex > -1) {
                    willRemoveIndexList.add(modifyIndex)
                }
            }
            /** [getShieldCounter] */
            if (action.actionType == 33 && action.actionDetail3 != 0) {
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail3 }
                if (modifyIndex > -1) {
                    willRemoveIndexList.add(modifyIndex)
                }
            }
            /** [getAbnormalField] */
            else if (action.actionType == 39) {
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail1 }
                if (modifyIndex > -1) {
                    willRemoveIndexList.add(modifyIndex)
                }
            }
            /** [getGiveValue] */
            else if (action.actionType in arrayOf(26, 27, 74)) {
                willRemoveIndexList.add(index)
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail1 }
                if (modifyIndex > -1) {
                    giveValueModifyList.add(modifyIndex to index)
                }
            }
            /** [getDamageBaseAtk] */
            else if (action.actionType == 103) {
                willRemoveIndexList.add(index)
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail2 }
                if (modifyIndex > -1) {
                    originList[modifyIndex] = originList[modifyIndex].append(originList[index])
                }
            }
            /** [getTotalCritical] */
            else if (action.actionType == 107) {
                willRemoveIndexList.add(index)
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail1 }
                if (modifyIndex > -1) {
                    totalCriticalModifyList.add(modifyIndex to index)
                }
            }
            /** [getHitCount] */
            else if (action.actionType == 75) {
                willRemoveIndexList.add(index)
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail2 }
                if (modifyIndex > -1) {
                    hitCountModifyList.add(modifyIndex to index)
                }
            }
            /** [getCountDown] */
            else if (action.actionType == 57) {
                var num = 1
                var content: D = D.Text("")
                arrayOf(action.actionDetail1, action.actionDetail2, action.actionDetail3).forEach { triggerActionId ->
                    if (triggerActionId != 0) {
                        val triggerActionIndex = actions.indexOfFirst { action -> action.actionId == triggerActionId }
                        if (triggerActionIndex > -1) {
                            willRemoveIndexList.add(triggerActionIndex)
                            val numDesc = D.Text("\n(${num++}) ")
                            content = D.Join(arrayOf(content, numDesc, originList[triggerActionIndex]))
                        }
                    }
                }
                originList[index] = originList[index].append(content)
            }
            /** [getTriggeredWhenAttacked] */
            else if (action.actionType == 114) {
                var num = 1
                var content: D = D.Text("")
                arrayOf(action.actionDetail1, action.actionDetail2, action.actionDetail3).forEach { triggerActionId ->
                    if (triggerActionId != 0) {
                        val triggerActionIndex = actions.indexOfFirst { action -> action.actionId == triggerActionId }
                        if (triggerActionIndex > -1) {
                            willRemoveIndexList.add(triggerActionIndex)
                            val numDesc = D.Text("\n(${num++}) ")
                            val triggerAction = actions[triggerActionIndex]
                            val triggerActionDesc = if (triggerAction.actionType == 1) {
                                triggerAction.getDamage(skillLevel, property, D.Format(R.string.target_attacking_enemy))
                            } else if (triggerAction.actionType == 46) {
                                triggerAction.getRatioDamage(skillLevel, D.Format(R.string.target_attacking_enemy))
                            } else {
                                originList[triggerActionIndex]
                            }
                            content = D.Join(arrayOf(content, numDesc, triggerActionDesc))
                        }
                    }
                }
                originList[index] = originList[index].append(content)
            }
            /** [getTriggeredWhenUseUB] */
            else if (action.actionType == 133) {
                var num = 1
                var content: D = D.Text("")
                arrayOf(action.actionDetail1, action.actionDetail2, action.actionDetail3).forEach { triggerActionId ->
                    if (triggerActionId != 0) {
                        val triggerActionIndex = actions.indexOfFirst { action -> action.actionId == triggerActionId }
                        if (triggerActionIndex > -1) {
                            willRemoveIndexList.add(triggerActionIndex)
                            val numDesc = D.Text("\n(${num++}) ")
                            content = D.Join(arrayOf(content, numDesc, originList[triggerActionIndex]))
                        }
                    }
                }
                originList[index] = originList[index].append(content)
            }
            /** [getRepeat] */
            else if (action.actionType == 136) {
                var num = 1
                var content: D = D.Text("")
                arrayOf(action.actionDetail1, action.actionDetail2).forEach { triggerActionId ->
                    if (triggerActionId != 0) {
                        val triggerActionIndex = actions.indexOfFirst { action -> action.actionId == triggerActionId }
                        if (triggerActionIndex > -1) {
                            willRemoveIndexList.add(triggerActionIndex)
                            val numDesc = D.Text("\n(${num++}) ")
                            content = D.Join(arrayOf(content, numDesc, originList[triggerActionIndex]))
                        }
                    }
                }
                originList[index] = originList[index].append(content)
            }
            /** [getConditionTrigger] */
            else if (action.actionType == 111) {
                val triggerActionId = action.actionDetail2
                if (triggerActionId != 0) {
                    val triggerActionIndex = actions.indexOfFirst { action -> action.actionId == triggerActionId }
                    if (triggerActionIndex > -1) {
                        willRemoveIndexList.add(triggerActionIndex)
                        originList[index] = originList[index].append(originList[triggerActionIndex])
                    }
                }
            }
            /** [getInjuredEnergy] */
            else if (action.actionType == 92) {
                willRemoveIndexList.add(index)
                val injuredEnergyContent = action.getInjuredEnergy()
                val modifyTypes = arrayOf(1, 9, 36, 46, 79)
                val willRemoveTypes = arrayOf(7, 93)
                rawDepends.forEachIndexed { dependIndex, dependActionId ->
                    if (dependActionId == action.actionId) {
                        val dependAction = actions[dependIndex]
                        if (dependAction.actionType in modifyTypes) {
                            originList[dependIndex] = originList[dependIndex].append(injuredEnergyContent)
                        } else if (dependAction.actionType in willRemoveTypes) {
                            val willRemoveModify = ModifyDescription(skillLevel, rawDepends, actions)
                            val targetIndex = when (dependAction.actionType) {
                                7 -> dependIndex
                                93 -> actions.indexOfFirst { it.actionId == dependAction.actionDetail1 }
                                else -> 0
                            }
                            if (targetIndex > -1) {
                                willRemoveModify.collectModify(targetIndex, injuredEnergyContent)
                                willRemoveModify.collectDepend()
                                willRemoveModify.forEachModify { modifyIndex, modifyContent ->
                                    if (actions[modifyIndex].actionType in modifyTypes) {
                                        originList[modifyIndex] =
                                            originList[modifyIndex].append(modifyContent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            /** [getExEquipPassive] */
            else if (action.actionType in arrayOf(901, 902)) {
                willRemoveIndexList.add(index)
                exEquipPassive = originList[index]
            }
            /** [getBranch] */
            else if (action.actionType in arrayOf(23, 28, 42, 53, 63)) {
                var pass = true
                if (action.isBranch()) {
                    if (actions.any { it.actionId > action.actionId && it.isBranch() &&
                                (it.actionDetail2 == action.actionId || it.actionDetail3 == it.actionId)
                    }) {
                        pass = false
                        willRemoveIndexList.add(index)
                    }
                }
                if (pass) {
                    val branch = action.getBranch(skillLevel, actions)
                    if (branch.isEmpty()) {
                        if (action.actionDetail2 == 0 && action.actionDetail3 == 0) {
                            willRemoveIndexList.add(index)
                        } else {
                            originList[index] = action.getUnknown()
                        }
                    } else {
                        willRemoveIndexList.add(index)
                        val andBranch = if (action.depend == null) {
                            branch
                        } else {
                            action.getAndBranch(skillLevel, actions, branch)
                        }
                        andBranch.forEach { item ->
                            branchModify.collectBranch(item.first, item.second, null)
                        }
                    }
                }
            }
            /** [getIgnoreProvocation] */
            else if (action.actionType == 93) {
                willRemoveIndexList.add(index)
                val ignoreProvocation = action.getIgnoreProvocation()
                val modifyIndex = actions.indexOfFirst { it.actionId == action.actionDetail1 }
                if (modifyIndex > -1) {
                    ignoreProvocationModify.collectModify(modifyIndex, ignoreProvocation)
                }
                ignoreProvocationModify.collectModify(index, ignoreProvocation)
            }
        }

        branchModify.collectDepend()
        branchModify.forEachModify { modifyIndex, modifyContent ->
            originList[modifyIndex] = originList[modifyIndex].insert(modifyContent)
        }

        ignoreProvocationModify.collectDepend()
        ignoreProvocationModify.forEachModify { modifyIndex, modifyContent ->
            originList[modifyIndex] = originList[modifyIndex].insert(modifyContent)
        }

        if (giveValueModifyList.isNotEmpty()) {
            giveValueModifyList.forEach { item ->
                originList[item.first] = originList[item.first].append(originList[item.second])
            }
        }

        if (totalCriticalModifyList.isNotEmpty()) {
            totalCriticalModifyList.forEach { item ->
                originList[item.first] = originList[item.first].append(originList[item.second])
            }
        }

        if (hitCountModifyList.isNotEmpty()) {
            hitCountModifyList.forEach { item ->
                originList[item.first] = originList[item.first].insert(originList[item.second])
            }
        }

        if (exEquipPassive != null) {
            originList.forEachIndexed { index, _ ->
                originList[index] = originList[index].insert(exEquipPassive)
            }
        }

        actions.forEachIndexed { index, action ->
            if (!willRemoveIndexList.contains(index)) {
                val targetModifier = action.getTargetModifier()
                if (targetModifier != null) {
                    originList[index] = originList[index].insert(targetModifier)
                }
            }
        }

        return if (willRemoveIndexList.isEmpty()) originList
        else originList.filterIndexed { index, _ -> !willRemoveIndexList.contains(index) }
    }

    private fun SkillAction.getDescription(skillLevel: Int, property: Property): D {
        return when (actionType) {
            901, 902 -> getExEquipPassive()
            90 -> getExSkillPassive(skillLevel)
            1 -> getDamage(skillLevel, property)
            2 -> getMove()
            3 -> getKnock()
            4 -> getHeal(skillLevel, property)
            6 -> getBarrier(skillLevel)
            7 -> D.Unknown/** [getTargetFocus] */
            8 -> getChangeSpeed(skillLevel)
            9 -> getAbnormalDamage(skillLevel)
            10, 115 -> getStatus(skillLevel, actions, if (isExEquipPassive) property else null)
            11 -> getCharm()
            12 -> getDarkness()
            13 -> getSilence()
            14 -> getChangeMode()
            15 -> getSummon()
            16 -> getChangeEnergy(skillLevel)
            17 -> getTrigger()
            18 -> getSustainDamage()
            20 -> getProvoke(skillLevel)
            21 -> getNoDamage(skillLevel)
            22 -> getChangePattern()
            23, 28, 42, 53, 63 -> D.Unknown/** [getBranch] */
            24 -> getRevival()
            26, 27, 74 -> getGiveValue(skillLevel, actions)
            30 -> getDestroy()
            32 -> getLifeSteal(skillLevel)
            33 -> getShieldCounter(skillLevel, property, actions)
            34, 102 -> getAccumulativeDamage(skillLevel)
            35 -> getChangeMark(skillLevel, actions)
            36 -> getDamageField(skillLevel, property)
            37 -> getHealField(skillLevel, property)
            38 -> getStatusField(skillLevel)
            39 -> getAbnormalField(skillLevel, actions)
            44 -> getWaveStartIdle()
            45 -> getSkillCounter()
            46 -> getRatioDamage(skillLevel)
            48 -> getRegeneration(skillLevel, property)
            49 -> getDispel()
            50 -> getSustainStatus(skillLevel)
            52 -> getChangeBodyWidth()
            54 -> getStealth()
            55 -> getMoveParts()
            56 -> getBlind()
            57 -> getCountDown()
            58 -> getRelieveField()
            59 -> getHpRecoveryDown(skillLevel)
            60, 77, 101 -> getMark()
            61 -> getFear()
            71 -> getResurrection(skillLevel, property)
            72 -> getDamageCut(skillLevel)
            73 -> getDamageAttenuation(skillLevel)
            75 -> getHitCount()
            78 -> getPassiveDamageUp()
            79 -> getFixedDamage()
            82 -> getEffectResistance()
            83 -> getSpeedOverlay(skillLevel)
            92 -> D.Unknown/** [getInjuredEnergy] */
            93 -> D.Unknown/** [getIgnoreProvocation] */
            95 -> getHiding()
            96 -> getEnergyField(skillLevel)
            97 -> getInjuredEnergyMark()
            98 -> getEnergyCut()
            99 -> getSpeedField()
            100 -> getAkinesiaInvalid()
            103 -> getDamageBaseAtk()
            104 -> getGrantState()
            105 -> getEnvironment()
            106 -> getVicariousInjuryGuard()
            107 -> getTotalCritical()
            109 -> getEnergyRestriction(skillLevel)
            110 -> getDotDamageUp()
            111 -> getConditionTrigger()
            112 -> getDurationExtension(skillLevel)
            114 -> getTriggeredWhenAttacked()
            116 -> getPersistence(skillLevel)
            117 -> getForceChangeSpeed(skillLevel)
            118 -> getGuts(skillLevel, property)
            119 -> getAbnormalStateForceHit()
            121 -> getTriggeredWhenHpZero()
            123 -> getDamageCutState()
            124 -> getFriendlyBarrier()
            125 -> getCannotBeTarget()
            128 -> getAbnormalDamageExtension()
            129 -> getConvertToDot()
            130 -> getReconcile()
            132 -> getDamageBoost(skillLevel)
            133 -> getTriggeredWhenUseUB()
            134 -> getFollowUpDamage()
            135 -> getDamageUp(skillLevel)
            136 -> getRepeat()
            else -> getUnknown()
        }
    }
}

fun getSkillEffectList(effectSkills: List<SkillItem>): List<SkillEffect> {
    val list = mutableListOf<SkillEffect>()
    effectSkills.forEach { skill ->
        if (skill.level > 0 && skill.skillData.actions.isNotEmpty()) {
            val processedActionIdSet = mutableSetOf<Int>()
            val actions = skill.skillData.actions
            actions.forEach { action ->
                val skillEffect = getSkillEffect(skill.level, action, actions, processedActionIdSet)
                if (skillEffect != null) {
                    list.add(skillEffect)
                }
            }
        }
    }
    return list.sortedByDescending { it.order }
}

private fun getSkillEffect(
    skillLevel: Int,
    action: SkillAction,
    actions: List<SkillAction>,
    processedActionIdSet: MutableSet<Int>
): SkillEffect? {
    if (processedActionIdSet.contains(action.actionId)) {
        return null
    }
    processedActionIdSet.add(action.actionId)
    return when (action.actionType) {
        1 -> null
        8 -> action.getChangeSpeedEffect(skillLevel)
        9 -> action.getAbnormalDamageEffect(skillLevel)
        10 -> action.getStatusEffect(skillLevel)//giveValue26->status10
        16 -> action.getChangeEnergyEffect(skillLevel)
        26 -> action.getGiveValueEffect(skillLevel, actions, processedActionIdSet)
        33 -> action.getShieldCounterEffect(skillLevel, actions, processedActionIdSet)
        35 -> action.getChangeMarkEffect()
        48 -> action.getRegenerationEffect(skillLevel)
        54 -> null
        59 -> action.getHpRecoveryDownEffect(skillLevel)
        72 -> action.getDamageCutEffect(skillLevel)
        73 -> action.getDamageAttenuationEffect(skillLevel)
        98 -> {
            var giveValue = 0.0
            val giveValueAction = actions.find { it.actionType == 26 && it.actionDetail1 == action.actionId }
            if (giveValueAction != null) {
                processedActionIdSet.add(giveValueAction.actionId)
                giveValue = giveValueAction.actionValue2 + giveValueAction.actionValue3 * skillLevel
            }
            action.getEnergyCutEffect(giveValue)
        }
        109 -> action.getEnergyRestrictionEffect(skillLevel)
        110 -> action.getDotDamageUpEffect()
        130 -> action.getReconcileEffect()
        else -> action.getUnknownEffect()
    }
}

private class ModifyDescription(
    private val skillLevel: Int,
    private val rawDepends: List<Int>,
    private val actions: List<SkillAction>,
) {
    private val processedModifyIndexList = mutableListOf<Int>()
    private val willModifyList = mutableListOf<Pair<Int, D>>()

    private fun collectDependIndex(index: Int): List<Int> {
        val list = mutableListOf<Int>()
        if (index > -1) {
            rawDepends.forEachIndexed { dependIndex, dependActionId ->
                if (dependActionId == actions[index].actionId && !processedModifyIndexList.contains(dependIndex)) {
                    processedModifyIndexList.add(dependIndex)
                    list.add(dependIndex)
                    list.addAll(collectDependIndex(dependIndex))
                }
            }
        }
        return list
    }

    fun forEachModify(action: (modifyIndex: Int, modifyContent: D) -> Unit) {
        if (willModifyList.isNotEmpty()) {
            willModifyList.forEach { item ->
                action(item.first, item.second)
            }
        }
    }

    fun collectDepend() {
        willModifyList.toTypedArray().forEach { item ->
            val modifyIndex = item.first
            val modifyContent = item.second
            val dependIndexList = collectDependIndex(modifyIndex)
            dependIndexList.forEach { dependIndex ->
                willModifyList.add(dependIndex to modifyContent)
            }
        }
    }

    fun collectModify(modifyIndex: Int, modifyContent: D) {
        if (!processedModifyIndexList.contains(modifyIndex)) {
            processedModifyIndexList.add(modifyIndex)
            willModifyList.add(modifyIndex to modifyContent)
        }
    }

    fun collectBranch(modifyActionId: Int, modifyContent: D, preContent: D?) {
        val content = if (preContent == null) {
            modifyContent
        } else {
            D.Join(arrayOf(preContent, D.Format(R.string.action_branch_and), modifyContent))
        }
        val modifyIndex = actions.indexOfFirst { it.actionId == modifyActionId }
        if (modifyIndex > -1 && !processedModifyIndexList.contains(modifyIndex)) {
            val modifyAction = actions[modifyIndex]
            if (modifyAction.isBranch()) {
                val andBranch = modifyAction.getBranch(skillLevel, actions)
                andBranch.forEach { andPair ->
                    collectBranch(andPair.first, andPair.second, content)
                }
            } else {
                willModifyList.add(modifyIndex to content)
            }
            processedModifyIndexList.add(modifyIndex)
        }
    }
}
