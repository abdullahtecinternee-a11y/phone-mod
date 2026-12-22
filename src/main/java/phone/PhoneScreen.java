package phone;

import com.cinemamod.mcef.MCEF;
import com.cinemamod.mcef.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;

public class PhoneScreen extends Screen {
    private static final int X = 10, Y = 30;
    private static MCEFBrowser browser; // kept open so your page stays
    private EditBox address;

    public PhoneScreen() {
        super(Component.literal("Phone"));
    }

    @Override
    protected void init() {
        if (!MCEF.isInitialized()) return;
        if (browser == null) browser = MCEF.createBrowser("https://www.google.com", false);
        double scale = minecraft.getWindow().getGuiScale();
        browser.resize((int) ((width - X * 2) * scale), (int) ((height - Y - 10) * scale));

        addRenderableWidget(Button.builder(Component.literal("<"), b -> browser.goBack())
                .bounds(X, 5, 20, 20).build());
        address = new EditBox(font, X + 25, 5, width - X * 2 - 25, 20, Component.literal("Address"));
        address.setMaxLength(2000);
        address.setHint(Component.literal("Type a website or search, then press Enter"));
        addRenderableWidget(address);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        if (browser != null && browser.isTextureReady()) {
            int w = width - X * 2, h = height - Y - 10;
            g.blit(RenderType::guiTextured, browser.getTextureLocation(), X, Y, 0, 0, w, h, w, h);
        } else {
            g.drawCenteredString(font, "Browser is loading...", width / 2, height / 2, 0xFFFFFF);
        }
    }

    private boolean onPage(double x, double y) {
        return browser != null && x >= X && x < width - X && y >= Y && y < height - 10;
    }

    private int px(double x) { return (int) ((x - X) * minecraft.getWindow().getGuiScale()); }
    private int py(double y) { return (int) ((y - Y) * minecraft.getWindow().getGuiScale()); }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!onPage(x, y)) return super.mouseClicked(x, y, button);
        setFocused(null);
        browser.setFocus(true);
        browser.sendMousePress(px(x), py(y), button);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (onPage(x, y)) browser.sendMouseRelease(px(x), py(y), button);
        return super.mouseReleased(x, y, button);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (onPage(x, y)) browser.sendMouseMove(px(x), py(y));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if (onPage(x, y)) browser.sendMouseWheel(px(x), py(y), sy, 0);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 || browser == null) return super.keyPressed(key, scan, mods); // Esc closes
        if (address.isFocused()) {
            if (key == 257 || key == 335) { // Enter
                String text = address.getValue().trim();
                if (text.contains(" ") || !text.contains(".")) {
                    text = "https://www.google.com/search?q="
                            + java.net.URLEncoder.encode(text, java.nio.charset.StandardCharsets.UTF_8);
                } else if (!text.contains("://")) {
                    text = "https://" + text;
                }
                browser.loadURL(text);
                setFocused(null);
                browser.setFocus(true);
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        browser.sendKeyPress(key, scan, mods);
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        if (browser != null && !address.isFocused()) browser.sendKeyRelease(key, scan, mods);
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (browser == null || address.isFocused()) return super.charTyped(c, mods);
        browser.sendKeyTyped(c, mods);
        return true;
    }
}
