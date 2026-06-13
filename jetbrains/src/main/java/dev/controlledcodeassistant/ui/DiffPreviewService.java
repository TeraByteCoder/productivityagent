package dev.controlledcodeassistant.ui;

import com.intellij.diff.DiffContentFactory;
import com.intellij.diff.DiffManager;
import com.intellij.diff.contents.DiffContent;
import com.intellij.diff.requests.SimpleDiffRequest;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

public class DiffPreviewService {
    public boolean showAndAskToApply(Project project, String originalText, String replacementText) {
        DiffContentFactory factory = DiffContentFactory.getInstance();
        DiffContent original = factory.create(originalText);
        DiffContent replacement = factory.create(replacementText);
        SimpleDiffRequest request = new SimpleDiffRequest(
                "Controlled Code Assistant Preview",
                original,
                replacement,
                "Current selection",
                "Proposed replacement"
        );
        DiffManager.getInstance().showDiff(project, request);

        int result = Messages.showYesNoDialog(
                project,
                "Apply the proposed replacement to the selected code?",
                "Apply AI Replacement",
                "Apply",
                "Reject",
                Messages.getQuestionIcon()
        );
        return result == Messages.YES;
    }
}
