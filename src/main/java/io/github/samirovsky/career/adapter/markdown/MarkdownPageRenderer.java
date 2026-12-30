package io.github.samirovsky.career.adapter.markdown;

import static java.util.stream.Collectors.joining;

import io.github.samirovsky.career.application.Format;
import io.github.samirovsky.career.application.Language;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.application.PageRenderer;
import io.github.samirovsky.career.application.ProfilePaths;
import io.github.samirovsky.career.application.Theme;
import io.github.samirovsky.career.application.View;
import java.util.Arrays;

/// Writes GitHub-flavoured pages. GitHub blocks scripts, so every button is a link to another page.
public final class MarkdownPageRenderer implements PageRenderer {

    static final String START = "<!-- career:start -->";
    static final String END = "<!-- career:end -->";

    private static final String PROFILE = "https://github.com/samirovsky";
    private static final String FROM_ROOT = "";
    private static final String FROM_PAGE = "../../";

    @Override
    public String render(View view, Messages messages) {
        String direction = messages.language().isRightToLeft() ? "rtl" : "ltr";
        return """
                <div dir="%s">

                # %s

                %s

                %s

                [%s](%s)

                </div>
                """.formatted(
                        direction,
                        messages.get("page.title"),
                        messages.get("page.about"),
                        diagram(view, messages, FROM_PAGE),
                        messages.get("page.profile"),
                        PROFILE);
    }

    @Override
    public String refreshReadme(String readme, Messages messages) {
        int start = readme.indexOf(START);
        int end = readme.indexOf(END);
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("The profile page needs %s and %s markers".formatted(START, END));
        }
        String generated = diagram(View.GROWTH, messages, FROM_ROOT);
        return readme.substring(0, start + START.length()) + "\n" + generated + "\n" + readme.substring(end);
    }

    private static String diagram(View view, Messages messages, String base) {
        return """
                <p>%s</p>

                %s

                <p>%s</p>

                <sub>%s</sub>""".formatted(
                        viewButtons(view, messages, base),
                        picture(view, messages, base),
                        languageButtons(view, messages.language(), base),
                        messages.get("view.%s.note".formatted(view.code())));
    }

    private static String viewButtons(View current, Messages messages, String base) {
        return Arrays.stream(View.values())
                .map(view -> button(
                        messages.get("view." + view.code()),
                        view == current,
                        base + ProfilePaths.page(view, messages.language())))
                .collect(joining(" "));
    }

    private static String languageButtons(View view, Language current, String base) {
        return Arrays.stream(Language.values())
                .map(language ->
                        button(language.nativeName(), language == current, base + ProfilePaths.page(view, language)))
                .collect(joining(" "));
    }

    private static String button(String label, boolean selected, String target) {
        return selected
                ? "<kbd>&nbsp;<b>● %s</b>&nbsp;</kbd>".formatted(label)
                : "<a href=\"%s\"><kbd>&nbsp;%s&nbsp;</kbd></a>".formatted(target, label);
    }

    private static String picture(View view, Messages messages, String base) {
        return """
                <picture>
                  <source media="(max-width: 600px) and (prefers-color-scheme: dark)" srcset="%s">
                  <source media="(max-width: 600px)" srcset="%s">
                  <source media="(prefers-color-scheme: dark)" srcset="%s">
                  <img alt="%s. %s" src="%s">
                </picture>""".formatted(
                        base + ProfilePaths.diagram(view, messages.language(), Format.NARROW, Theme.DARK),
                        base + ProfilePaths.diagram(view, messages.language(), Format.NARROW, Theme.LIGHT),
                        base + ProfilePaths.diagram(view, messages.language(), Format.WIDE, Theme.DARK),
                        messages.get("view." + view.code()),
                        messages.get("view.%s.note".formatted(view.code())),
                        base + ProfilePaths.diagram(view, messages.language(), Format.WIDE, Theme.LIGHT));
    }
}
