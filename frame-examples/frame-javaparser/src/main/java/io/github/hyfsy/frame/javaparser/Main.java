
package io.github.hyfsy.frame.javaparser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.nodeTypes.NodeWithModifiers;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ExplicitConstructorInvocationStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.type.PrimitiveType;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.ast.type.VoidType;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

public class Main {

    private static boolean methodBodyThrowException = true;
    private static boolean removePackageAccessMethod = false;

    private static final String sourceDir = "C:\\Users\\user\\Desktop\\test\\project\\frame-parent\\frame-examples\\frame-center";
    private static final String saveDir = "C:\\Users\\user\\Desktop\\test\\project\\frame-parent\\frame-examples\\frame-center2";

    private static List<String> lowLevelHandleClasses = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        lowLevelHandleClasses.add("io.github.hyfsy.frame.examples.service3.test.FileSystemClassLoader");
        File srcDir = new File(sourceDir);
        processDirectory(srcDir.toPath());
    }

    private static void processDirectory(Path dir) throws Exception {
        Files.walk(dir).forEach(p -> {
            if (p.toString().endsWith(".java")) {
                try {
                    processJavaFile(dir, p);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            else if (p.toString().endsWith("pom.xml")) {
                try {
                    String name = p.toString().substring(dir.toString().length());
                    File file = new File(saveDir + File.separator + name);
                    if (!file.getParentFile().exists()) {
                        file.getParentFile().mkdirs();
                    }
                    Files.copy(p, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    private static void processJavaFile(Path dir, Path file) throws Exception {
        CompilationUnit cu = StaticJavaParser.parse(file);
        DesensitizationClassVisitor cv = new DesensitizationClassVisitor(methodBodyThrowException, removePackageAccessMethod);
        cu.accept(cv, null);
        if (!cv.needDeleteFile()) {
            String name = file.toString().substring(dir.toString().length());
            write(cu.toString(), saveDir + File.separator + name);
        }
    }

    private static class DesensitizationClassVisitor extends VoidVisitorAdapter<Void> {

        private final boolean methodBodyThrowException;
        private final boolean removePackageAccessMethod;

        private boolean needDeleteFile = false;

        private final Stack<String> packageName = new Stack<>();
        private final Stack<String> className = new Stack<>();
        private final Stack<Boolean> isInterfaceOrAnnotationDefaultPublic = new Stack<>();

        public DesensitizationClassVisitor(boolean methodBodyThrowException, boolean removePackageAccessMethod) {
            this.methodBodyThrowException = methodBodyThrowException;
            this.removePackageAccessMethod = removePackageAccessMethod;
        }

        public boolean needDeleteFile() {
            return needDeleteFile;
        }

        @Override
        public void visit(final CompilationUnit n, Void arg) {
            if (n.getTypes().isNonEmpty() && needDeleteFile(n.getType(0))) {
                needDeleteFile = true;
                return;
            }
            // n.getTypes().removeIf(t -> needDeleteFile(t) || needDelete(t));

            List<TypeDeclaration<?>> types = new ArrayList<>(n.getTypes());
            while (!types.isEmpty()) {
                TypeDeclaration<?> type = types.get(0);
                if (needDeleteFile(type) || needDelete(type)) {
                    type.remove();
                }
                else {
                    // NodeList<BodyDeclaration<?>> members = type.getMembers();
                    type.getMembers().removeIf(member -> {
                        // for (BodyDeclaration<?> member : members) {
                        boolean _isInterfaceOrAnnotationDefaultPublic = type instanceof AnnotationDeclaration || type.isClassOrInterfaceDeclaration() && ((ClassOrInterfaceDeclaration) type).isInterface();
                            if (member instanceof FieldDeclaration) {
                                FieldDeclaration field = (FieldDeclaration) member;

                                // 内部注解有引用的，否则删除会报错
                                boolean isString = field.getVariables().stream()
                                        .map(v -> v.getType().asString().equals("String")).findFirst().orElse(false);
                                if (needDelete(field, _isInterfaceOrAnnotationDefaultPublic) && !isString) {
                                    return true;
                                }

                            } else if (member instanceof MethodDeclaration) {
                                MethodDeclaration method = (MethodDeclaration) member;
                                if (needDelete(method, _isInterfaceOrAnnotationDefaultPublic) && !lowLevelHandleClasses.contains(type.getFullyQualifiedName().orElse(""))) {
                                    // member.remove();
                                    return true;
                                }
                            } else if (member instanceof ConstructorDeclaration) {
                                ConstructorDeclaration constructor = (ConstructorDeclaration) member;

                                BlockStmt body = constructor.getBody();
                                NodeList<Statement> statements = body.getStatements();

                                boolean explicitConstructorInvocationStmt = false;
                                if (statements.isNonEmpty()) {
                                    explicitConstructorInvocationStmt = body.getStatement(0).isExplicitConstructorInvocationStmt();
                                    if (explicitConstructorInvocationStmt) {
                                        boolean aThis = ((ExplicitConstructorInvocationStmt) body.getStatement(0)).isThis();
                                        if (aThis) {
                                            return true; // delete 只留super
                                        }
                                    }
                                }

                            } else if (member instanceof InitializerDeclaration) {
                                // member.remove();
                                return true;
                            } else if (member instanceof TypeDeclaration) {
                                TypeDeclaration<?> t = (TypeDeclaration<?>) member;
                                types.add(t);
                            }
                        // }
                        return false;
                    });

                }
                types.remove(0);
            }

            super.visit(n, arg);
        }

        @Override
        public void visit(PackageDeclaration n, Void arg) {
            this.packageName.push(n.getNameAsString());
            super.visit(n, arg);
            // this.packageName.pop();
        }
        @Override
        public void visit(AnnotationDeclaration n, Void arg) {
            if (needDeleteFile(n) || needDelete(n)) {
                return;
            }
            this.className.push(n.getNameAsString());
            this.isInterfaceOrAnnotationDefaultPublic.push(true);
            super.visit(n, arg);
            this.isInterfaceOrAnnotationDefaultPublic.pop();
            this.className.pop();
        }
        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            if (needDeleteFile(n) || needDelete(n)) {
                return;
            }
            this.className.push(n.getNameAsString());
            this.isInterfaceOrAnnotationDefaultPublic.push(n.isInterface());
            super.visit(n, arg);
            this.isInterfaceOrAnnotationDefaultPublic.pop();
            this.className.pop();
        }
        @Override
        public void visit(EnumDeclaration n, Void arg) {
            if (needDeleteFile(n) || needDelete(n)) {
                return;
            }
            this.className.push(n.getNameAsString());
            this.isInterfaceOrAnnotationDefaultPublic.push(false);
            super.visit(n, arg);
            this.isInterfaceOrAnnotationDefaultPublic.pop();
            this.className.pop();
        }
        @Override
        public void visit(RecordDeclaration n, Void arg) {
            if (needDeleteFile(n) || needDelete(n)) {
                return;
            }
            this.className.push(n.getNameAsString());
            this.isInterfaceOrAnnotationDefaultPublic.push(false);
            super.visit(n, arg);
            this.isInterfaceOrAnnotationDefaultPublic.pop();
            this.className.pop();
        }

        @Override
        public void visit(MethodDeclaration n, Void arg) {
            // if (needDelete(n, isInterfaceOrAnnotationDefaultPublic.peek())) {
            //     return;
            // }

            // skip
            if (needSkipMethod(n, isInterfaceOrAnnotationDefaultPublic.peek())) {
                super.visit(n, arg);
                return;
            }
            n.setBody(StaticJavaParser.parseBlock(methodBody(n.getType())));
            super.visit(n, arg);
        }

        @Override
        public void visit(ConstructorDeclaration n, Void arg) {
            // BlockStmt body = n.getBody();
            // NodeList<Statement> statements = body.getStatements();

            // boolean explicitConstructorInvocationStmt = false;
            // if (statements.isNonEmpty()) {
            //     explicitConstructorInvocationStmt = body.getStatement(0).isExplicitConstructorInvocationStmt();
            //     if (explicitConstructorInvocationStmt) {
            //         boolean aThis = ((ExplicitConstructorInvocationStmt) body.getStatement(0)).isThis();
            //         if (aThis) {
            //             return; // delete
            //         }
            //     }
            // }
            n.getBody().getStatements().removeIf(s -> !s.isExplicitConstructorInvocationStmt());
            // BlockStmt blockStmt = StaticJavaParser.parseBlock();
            // blockStmt.addStatement(0, statements.get(0));
            n.getBody().addStatement(methodCodeBody(new VoidType()));
            // n.setBody();
            super.visit(n, arg);
        }

        @Override
        public void visit(InitializerDeclaration n, Void arg) {
            // delete
        }

        @Override
        public void visit(FieldDeclaration n, Void arg) {
            //
            // // 内部注解有引用的，否则删除会报错
            // if (needDelete(n, isInterfaceOrAnnotationDefaultPublic.peek()) && !(n.hasModifier(Modifier.Keyword.STATIC)
            //         && n.hasModifier(Modifier.Keyword.FINAL))) {
            //     return;
            // }

            if (!isConstant(n) && !isInterfaceOrAnnotationDefaultPublic.peek()) {

                for (VariableDeclarator variable : n.getVariables()) {
                    if (n.isFinal() || isInterfaceOrAnnotationDefaultPublic.peek()) {
                        if (variable.getType().isPrimitiveType()) {
                            switch (((PrimitiveType)variable.getType()).getType()) {
                                case BOOLEAN:
                                    variable.setInitializer("false");
                                    break;
                                case BYTE:
                                case CHAR:
                                case SHORT:
                                case INT:
                                case LONG:
                                case FLOAT:
                                case DOUBLE:
                                    variable.setInitializer("0");
                                    break;
                            }
                        }
                        else if (variable.getType().asString().equals("String")) {
                            // variable.setInitializer("\"\"");
                        }
                        else {
                            variable.setInitializer("null");
                        }
                    }
                    else {
                        variable.setInitializer((Expression)null);
                    }
                }
            }
            super.visit(n, arg);
        }

        private boolean needDeleteFile(TypeDeclaration<?> type) {
            boolean isInnerClass = type.getNameAsString().contains("$");
            return isInnerClass && !type.isPublic();
        }

        private boolean needSkipMethod(NodeWithModifiers<?> type, boolean isInterface) {
            if (type.hasModifier(Modifier.Keyword.ABSTRACT) || isInterface && (!type.hasModifier(Modifier.Keyword.DEFAULT) || !type.hasModifier(Modifier.Keyword.STATIC))) {
                return true;
            }
            return false;
        }

        private boolean needDelete(NodeWithModifiers<?> type) {
            return needDelete(type, false);
        }

        private boolean needDelete(NodeWithModifiers<?> type, boolean isInterface) {
            return type.hasModifier(Modifier.Keyword.PRIVATE)
                    || !isInterfaceDefaultPubic(type, isInterface) && removePackageAccessMethod && !type.hasModifier(Modifier.Keyword.PRIVATE)
                    && !type.hasModifier(Modifier.Keyword.PROTECTED) && !type.hasModifier(Modifier.Keyword.PUBLIC);
        }

        private boolean isInterfaceDefaultPubic(NodeWithModifiers<?> type, boolean isInterface) {
            return isInterface && !type.hasModifier(Modifier.Keyword.PROTECTED) && !type.hasModifier(Modifier.Keyword.PUBLIC);
        }

        private boolean isConstant(NodeWithModifiers<?> type) {
            return type.hasModifier(Modifier.Keyword.PUBLIC) && type.hasModifier(Modifier.Keyword.STATIC)
                    && type.hasModifier(Modifier.Keyword.FINAL);
        }

        private String methodBody(Type type) {
            return "{" + methodCodeBody(type) + "}";
        }

        private String methodCodeBody(Type type) {
            if (!methodBodyThrowException) {
                if (type instanceof PrimitiveType) {
                    switch (((PrimitiveType)type).getType()) {
                        case BOOLEAN:
                            return "return false;";
                        case BYTE:
                        case CHAR:
                        case SHORT:
                        case INT:
                        case LONG:
                        case FLOAT:
                        case DOUBLE:
                            return "return 0;";
                        default:
                            throw new UnsupportedOperationException(type.asString());
                    }
                } else if (type instanceof VoidType) {
                    return "return;";
                } else {
                    return "return null;";
                }
            } else {
                String fullClassName = packageName.peek() + "." + className.peek();
                return "throw new IllegalStateException(\"" + fullClassName + " was loaded by \" + " + className.peek()
                        + ".class.getClassLoader() + \", it should be loaded by Core Project Container. Can not load this fake sdk class.\");";
            }
        }
    }

    private static void write(String code, String filePath) {
        File saveFile = new File(filePath);
        if (!saveFile.getParentFile().exists()) {
            saveFile.getParentFile().mkdirs();
        }
        try (FileWriter writer = new FileWriter(saveFile)) {
            writer.write(code);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
