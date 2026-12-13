package com.shadow;

public class XRay extends Module {
    public XRay() { super("XRay"); }
    // X-Ray в 1.21.4 требует миксинов (перехват BlockRenderManager).
    // Пока оставим как заглушку, чтобы не сломать сборку.
}
