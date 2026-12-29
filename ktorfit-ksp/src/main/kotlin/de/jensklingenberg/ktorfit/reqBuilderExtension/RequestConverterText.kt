package de.jensklingenberg.ktorfit.reqBuilderExtension

import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ksp.toClassName
import de.jensklingenberg.ktorfit.model.ParameterData
import de.jensklingenberg.ktorfit.model.annotations.ParameterAnnotation.RequestType
import de.jensklingenberg.ktorfit.model.converterHelper

fun FunSpec.Builder.addRequestConverterText(parameterDataList: List<ParameterData>) =
    apply {
        for (parameter in parameterDataList) {
            val requestType = parameter.findAnnotationOrNull<RequestType>()?.requestType?.toClassName() ?: continue
            if (parameter.type.parameterType.isMarkedNullable) {
                addStatement(
                    "val %L: %T = %L?.let { %L.convertParameterType(it,it::class,%T::class) }",
                    parameter.name,
                    requestType.copy(nullable = true),
                    parameter.name,
                    converterHelper.objectName,
                    requestType,
                )
            } else {
                addStatement(
                    "val %L: %T = %L.convertParameterType(%L,%L::class,%T::class)",
                    parameter.name,
                    requestType,
                    converterHelper.objectName,
                    parameter.name,
                    parameter.name,
                    requestType,
                )
            }
        }
    }
