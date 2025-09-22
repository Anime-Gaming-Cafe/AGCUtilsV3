package de.animegamingcafe.agcutilsv3.utils

fun mergeJson(targetJson: MutableMap<String, Any>, defaultJson: MutableMap<String, Any>) {
    for ((key, value) in defaultJson) {
        if (!targetJson.containsKey(key)) {
            targetJson[key] = value
        } else if (value is Map<*, *> && targetJson[key] is Map<*, *>) {
            mergeJson(
                targetJson[key] as MutableMap<String, Any>,
                value as MutableMap<String, Any>
            )
        }
    }
}