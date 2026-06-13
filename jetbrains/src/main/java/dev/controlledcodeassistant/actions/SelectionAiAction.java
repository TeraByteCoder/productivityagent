package dev.controlledcodeassistant.actions;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import dev.controlledcodeassistant.ai.AiClient;
import dev.controlledcodeassistant.ai.AiRequest;
import dev.controlledcodeassistant.ai.AiResponse;
import dev.controlledcodeassistant.ai.DeepSeekClient;
import dev.controlledcodeassistant.context.ContextBuilder;
import dev.controlledcodeassistant.context.SelectionContext;
import dev.controlledcodeassistant.prompts.PromptBuilder;
import dev.controlledcodeassistant.prompts.PromptType;
import dev.controlledcodeassistant.settings.ApiKeyStore;
import dev.controlledcodeassistant.settings.AssistantSettingsState;
import dev.controlledcodeassistant.settings.FunctionBodyInstructionMode;
import dev.controlledcodeassistant.settings.UsageTracker;
import dev.controlledcodeassistant.ui.DiffPreviewService;
import dev.controlledcodeassistant.ui.InstructionDialog;
import dev.controlledcodeassistant.ui.Notifications;
import dev.controlledcodeassistant.write.SelectionReplacer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

abstract class SelectionAiAction extends AnAction {
    private final PromptType promptType;
    private final String dialogTitle;
    private final String instructionPrompt;
    private final boolean requireInstruction;
    private final ContextBuilder contextBuilder = new ContextBuilder();
    private final PromptBuilder promptBuilder = new PromptBuilder();
    private final InstructionDialog instructionDialog = new InstructionDialog();
    private final DiffPreviewService diffPreviewService = new DiffPreviewService();
    private final SelectionReplacer selectionReplacer = new SelectionReplacer();
    private final Notifications notifications = new Notifications();
    private final ApiKeyStore apiKeyStore = new ApiKeyStore();
    private final UsageTracker usageTracker = new UsageTracker();

    SelectionAiAction(
            PromptType promptType,
            String dialogTitle,
            String instructionPrompt,
            boolean requireInstruction
    ) {
        this.promptType = promptType;
        this.dialogTitle = dialogTitle;
        this.instructionPrompt = instructionPrompt;
        this.requireInstruction = requireInstruction;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        if (project == null || editor == null) {
            return;
        }

        if (!contextBuilder.hasSelection(editor)) {
            notifications.info(project, "Select code before running Controlled Code Assistant.");
            return;
        }

        String apiKey = apiKeyStore.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            notifications.error(project, "Configure your DeepSeek API key in Settings | Tools | Controlled Code Assistant.");
            return;
        }

        AssistantSettingsState.StateData settings = AssistantSettingsState.getInstance().getState();
        FunctionBodyInstructionMode functionBodyInstructionMode = FunctionBodyInstructionMode.fromStoredValue(settings.functionBodyInstructionMode);
        String instruction = instruction(project, functionBodyInstructionMode);
        if (instruction == null || (shouldRequireInstruction(functionBodyInstructionMode) && instruction.isBlank())) {
            notifications.info(project, "No instruction provided. No changes were made.");
            return;
        }

        boolean includeNearbyContext = settings.includeNearbyContext
                || (promptType == PromptType.GENERATE_FUNCTION_BODY
                && functionBodyInstructionMode == FunctionBodyInstructionMode.COMMENT_ABOVE_FUNCTION);
        SelectionContext context = contextBuilder.build(editor, includeNearbyContext);
        String userPrompt = promptBuilder.buildUserPrompt(promptType, context, instruction, functionBodyInstructionMode);
        AiRequest request = new AiRequest(
                settings.model,
                settings.temperature,
                settings.maxOutputTokens,
                List.of(
                        new AiRequest.Message("system", PromptBuilder.SYSTEM_PROMPT),
                        new AiRequest.Message("user", userPrompt)
                )
        );

        AiClient aiClient = new DeepSeekClient(settings.baseUrl);
        new Task.Backgroundable(project, dialogTitle, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setText("Requesting replacement code...");
                try {
                    AiResponse response = aiClient.complete(request, apiKey);
                    ApplicationManager.getApplication().invokeLater(() -> {
                        notifications.info(project, usageTracker.recordUsage(response.usage(), settings));
                        previewAndMaybeApply(project, editor, context.selectedCode(), response.replacementCode());
                    });
                } catch (Exception exception) {
                    ApplicationManager.getApplication().invokeLater(() ->
                            notifications.error(project, "AI request failed: " + exception.getMessage()));
                }
            }
        }.queue();
    }

    private String instruction(Project project, FunctionBodyInstructionMode functionBodyInstructionMode) {
        if (promptType != PromptType.GENERATE_FUNCTION_BODY || functionBodyInstructionMode == FunctionBodyInstructionMode.MANUAL) {
            return instructionDialog.ask(project, dialogTitle, instructionPrompt);
        }
        return switch (functionBodyInstructionMode) {
            case COMMENT_ABOVE_FUNCTION -> "Use the comment directly above the selected function as the behavior instruction.";
            case COMMENT_INSIDE_FUNCTION -> "Use the comment inside the selected function/body as the behavior instruction.";
            case MANUAL -> "";
        };
    }

    private boolean shouldRequireInstruction(FunctionBodyInstructionMode functionBodyInstructionMode) {
        if (promptType == PromptType.GENERATE_FUNCTION_BODY && functionBodyInstructionMode != FunctionBodyInstructionMode.MANUAL) {
            return false;
        }
        return requireInstruction;
    }

    private void previewAndMaybeApply(Project project, Editor editor, String originalText, String replacementText) {
        if (replacementText == null || replacementText.isBlank()) {
            notifications.error(project, "The model returned an empty replacement. No changes were made.");
            return;
        }
        if (diffPreviewService.showAndAskToApply(project, originalText, replacementText)) {
            selectionReplacer.replace(project, editor, replacementText);
        }
    }
}
