package io.github.hyfsy.frame.javaparser;

import com.squareup.javapoet.*;

import javax.lang.model.element.Modifier;

public class JavaPoetMain {
    public static void main(String[] args) {
        TypeSpec.Builder builder = TypeSpec.classBuilder(ClassName.get("io.github.hyfsy.frame.javaparser.generated", "Main", "A"));
        // builder.addEnumConstant("A");
        builder.addInitializerBlock(CodeBlock.builder().add("System.out.println(\"init\");\n")
                        // .addNamed("name", "anme", "value");
                        .addStatement("System.out.println(\"statement\")")
                .build());
        builder.addField(FieldSpec.builder(TypeName.get(String.class), "name", Modifier.PUBLIC).build());
        builder.addJavadoc("This is a javadoc\n");
        TypeSpec build = builder.build();
        System.out.println(build.toString());

    }
}
