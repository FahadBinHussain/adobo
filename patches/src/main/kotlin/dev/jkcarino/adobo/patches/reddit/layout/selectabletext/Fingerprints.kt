package dev.jkcarino.adobo.patches.reddit.layout.selectabletext

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS_DESCRIPTOR =
    "Ldev/jkcarino/extension/reddit/frontpage/SelectableTextPatch;"

internal object SelectionContainerCallStubFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "callSelectionContainer",
    returnType = "V",
)

internal object SelectionContainerLambdaFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/compose/foundation/text/selection/SelectionContainerKt\$SelectionContainer\$3\$1\$1;",
            name = "<init>",
        ),
    ),
)

internal fun selectionContainerImplFingerprint(lambdaClass: String) = Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = lambdaClass,
            name = "<init>",
            opcode = Opcode.INVOKE_DIRECT,
        ),
    ),
)

internal fun selectionContainerFingerprint(implClass: String, implMethodName: String) = Fingerprint(
    definingClass = implClass,
    returnType = "V",
    parameters = listOf("I", "I", "L", "L", "L"),
    filters = listOf(
        methodCall(
            definingClass = implClass,
            name = implMethodName,
        ),
    ),
)

internal object RichTextCompositionLocalFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "L",
        "L",
        "L",
        "Z",
        "L",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "L",
        "I",
        "I",
        "I",
    ),
    filters = listOf(
        opcode(Opcode.FILLED_NEW_ARRAY),
        methodCall(
            returnType = "Landroidx/compose/runtime/internal/a;",
            location = MatchAfterWithin(15),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            parameters = listOf("[L", "Lkotlin/jvm/functions/Function2;", "L", "I"),
            returnType = "V",
            location = MatchAfterWithin(4),
        ),
    ),
)

internal object BaseHtmlTextViewSelectableFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lcom/reddit/basehtmltextview/BaseHtmlTextView;",
        ),
        methodCall(
            smali = "Landroid/widget/TextView;->setTextIsSelectable(Z)V",
        ),
    ),
)
