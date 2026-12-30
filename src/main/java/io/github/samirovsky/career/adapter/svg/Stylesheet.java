package io.github.samirovsky.career.adapter.svg;

/// The styles every diagram shares.
final class Stylesheet {

    private Stylesheet() {}

    static String of(Palette palette, boolean rightToLeft) {
        return """
                text{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI','Noto Sans','PingFang SC','Microsoft YaHei','Noto Sans SC',Helvetica,Arial,sans-serif;font-size:12px;fill:%2$s;direction:%7$s}
                .strong{font-size:14px;font-weight:600;fill:%1$s}
                .big{font-size:26px;font-weight:700;fill:%1$s}
                .figure{font-size:40px;font-weight:700;fill:%1$s}
                .role{font-size:14px}
                .did{font-size:18px;fill:%1$s}
                .body{font-size:13px;fill:%1$s}
                .gain{font-size:14px;font-weight:600;fill:%6$s}
                .accent{fill:%6$s}
                .band{stroke:%5$s;stroke-width:1.5}
                .veil{fill:%5$s;opacity:0;rx:0}
                .node{fill:%5$s;stroke:%1$s;stroke-width:2}
                .head{fill:%6$s;stroke:%5$s;stroke-width:3}
                .tick{fill:none;stroke:%3$s}
                .span{stroke:%3$s;stroke-width:3;stroke-linecap:round}
                .panel{fill:%4$s;stroke:%3$s}
                .lane{fill:%4$s}
                .wire{fill:none;stroke:%3$s;stroke-width:1.5}
                .hop{fill:none;stroke:%6$s;stroke-width:4;stroke-linecap:round;stroke-dasharray:22 300;opacity:0}
                .glow{fill:%6$s;fill-opacity:.12;stroke:%6$s;stroke-width:2;opacity:0}
                .slot{fill:%3$s;opacity:.45}
                .mark{fill:%6$s}
                .scene{opacity:0}
                """.formatted(
                        palette.text(),
                        palette.muted(),
                        palette.line(),
                        palette.panel(),
                        palette.page(),
                        palette.accent(),
                        rightToLeft ? "rtl" : "ltr");
    }
}
