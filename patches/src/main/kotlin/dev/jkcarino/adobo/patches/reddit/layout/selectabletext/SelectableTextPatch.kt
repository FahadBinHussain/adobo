package dev.jkcarino.adobo.patches.reddit.layout.selectabletext

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import dev.jkcarino.adobo.patches.reddit.misc.firebase.spoofCertificateHashPatch
import dev.jkcarino.adobo.patches.reddit.shared.COMPATIBILITY_REDDIT

@Suppress("unused")
val selectableTextPatch = patch(
    name = "Selectable text",
    description = "Allows selecting and copying text in Reddit posts and comments.",
    default = false
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    extendWith("extensions/reddit/frontpage.mpe")

    dependsOn(spoofCertificateHashPatch)

    execute {
        val lambdaClass = SelectionContainerLambdaFingerprint.originalClassDef.type
        val implMethod = selectionContainerImplFingerprint(lambdaClass).originalMethod
        val selectionContainerMethod = selectionContainerFingerprint(
            implClass = implMethod.definingClass,
            implMethodName = implMethod.name,
        ).originalMethod

        val composerType = selectionContainerMethod.parameterTypes[2]
        val modifierType = selectionContainerMethod.parameterTypes[3]
        val contentType = selectionContainerMethod.parameterTypes[4]

        SelectionContainerCallStubFingerprint.method.addInstructions(
            0,
            """
                check-cast p2, $composerType
                check-cast p3, $modifierType
                check-cast p4, $contentType
                invoke-static/range {p0 .. p4}, $selectionContainerMethod
                return-void
            """,
        )

        RichTextCompositionLocalFingerprint.let { match ->
            val providerIndex = match.instructionMatches.last().index
            val contentRegister = match.instructionMatches.last().instruction.registersUsed[1]
            val invoke = if (contentRegister <= 15) {
                "invoke-static {v$contentRegister}"
            } else {
                "invoke-static/range {v$contentRegister .. v$contentRegister}"
            }

            match.method.addInstructions(
                providerIndex,
                """
                    $invoke, $EXTENSION_CLASS_DESCRIPTOR->wrap(Ljava/lang/Object;)Lkotlin/jvm/functions/Function2;
                    move-result-object v$contentRegister
                """,
            )
        }

        // Legacy BaseHtmlTextView callers exist in older Reddit versions (e.g. 2026.24.0)
        // and may be absent in newer releases like 2026.47.0.
        BaseHtmlTextViewSelectableFingerprint.matchAllOrNull()?.forEach { match ->
            val setSelectableMatch = match.instructionMatches.last()
            val boolRegister = setSelectableMatch.instruction.registersUsed[1]

            match.method.addInstruction(
                index = setSelectableMatch.index,
                smaliInstructions = "const/4 v$boolRegister, 0x1",
            )
        }
    }
}
