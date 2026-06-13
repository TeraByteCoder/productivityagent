package dev.controlledcodeassistant.ui;

import com.intellij.diff.DiffContentFactory;
import com.intellij.diff.DiffManager;
import com.intellij.diff.DiffRequestPanel;
import com.intellij.diff.contents.DiffContent;
import com.intellij.diff.requests.SimpleDiffRequest;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import org.jetbrains.annotations.Nullable;

import javax.swing.JComponent;
import java.awt.Dimension;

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
        DiffPreviewDialog dialog = new DiffPreviewDialog(project, request);
        return dialog.showAndGet();
    }

    private static class DiffPreviewDialog extends DialogWrapper {
        private final Disposable disposable = Disposer.newDisposable("ControlledCodeAssistantDiffPreview");
        private final DiffRequestPanel diffPanel;

        DiffPreviewDialog(Project project, SimpleDiffRequest request) {
            super(project, true);
            setTitle("Controlled Code Assistant Preview");
            setOKButtonText("Apply");
            setCancelButtonText("Reject");
            diffPanel = DiffManager.getInstance().createRequestPanel(project, disposable, null);
            diffPanel.setRequest(request);
            init();
        }

        @Override
        protected @Nullable JComponent createCenterPanel() {
            JComponent component = diffPanel.getComponent();
            component.setPreferredSize(new Dimension(1000, 700));
            return component;
        }

        @Override
        protected void doOKAction() {
            super.doOKAction();
            Disposer.dispose(disposable);
        }

        @Override
        public void doCancelAction() {
            super.doCancelAction();
            Disposer.dispose(disposable);
        }
    }
}
