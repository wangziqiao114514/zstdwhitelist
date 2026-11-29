package com.linearpast.minecraftmanager;

import com.linearpast.minecraftmanager.entity.Operators;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.FileTemplateResolver;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 模板可渲染性冒烟测试：不启动 Spring 容器、不连数据库，
 * 用 FileTemplateResolver 把每个模板真实渲染一遍，捕获语法/表达式错误。
 */
class TemplateRenderTest {

    private static final Path TEMPLATE_DIR = Path.of("src/main/resources/templates");

    private SpringTemplateEngine engine() {
        FileTemplateResolver resolver = new FileTemplateResolver();
        resolver.setPrefix(TEMPLATE_DIR.toAbsolutePath() + File.separator);
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    private WebContext context() {
        JakartaServletWebApplication app =
                JakartaServletWebApplication.buildApplication(new MockServletContext());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServerName("localhost");
        request.setServerPort(8484);
        IWebExchange exchange = app.buildExchange(request, new MockHttpServletResponse());
        WebContext ctx = new WebContext(exchange);

        Operators admin = new Operators();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setNickname("管理员");
        Map<String, Object> session = new HashMap<>();
        session.put("adminAccount", admin);
        session.put("isLoggedIn", true);
        session.put("mcName", "Steve");
        session.put("qq", "123456");
        ctx.setVariable("session", session);
        ctx.setVariable("error", null);
        ctx.setVariable("avatar", null);
        ctx.setVariable("email", "admin@example.com");
        ctx.setVariable("passCount", 3);
        ctx.setVariable("unmarkCount", 2);
        ctx.setVariable("denyCount", 1);
        return ctx;
    }

    @Test
    void allTemplatesRenderWithoutError() throws Exception {
        assertThat(Files.isDirectory(TEMPLATE_DIR)).isTrue();
        List<Path> files;
        try (Stream<Path> walk = Files.walk(TEMPLATE_DIR)) {
            files = walk.filter(p -> p.toString().endsWith(".html")).toList();
        }
        assertThat(files).isNotEmpty();

        SpringTemplateEngine engine = engine();
        int rendered = 0;
        for (Path file : files) {
            String name = TEMPLATE_DIR.relativize(file).toString()
                    .replace(File.separatorChar, '/')
                    .replaceAll("\\.html$", "");
            String html = engine.process(name, context());
            assertThat(html).as("template " + name).isNotBlank();
            rendered++;
        }
        System.out.println("[TemplateRenderTest] rendered " + rendered + " templates");
    }
}
