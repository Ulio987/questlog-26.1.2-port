// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui.components.toasts;

import org.infernalstudios.questlog.client.gui.QuestlogGuiSet;
import org.infernalstudios.questlog.util.texture.Texture;

public abstract class QuestlogToast extends AbstractToast {

    @Override
    protected Texture getBackground() {
        return QuestlogGuiSet.DEFAULT.toast;
    }
}
