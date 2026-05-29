package com.mooctest.judge;

import javax.tools.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryJavaCompiler {

    private final JavaCompiler compiler;
    private final InMemoryFileManager fileManager;
    private final List<String> compilerOptions;

    public InMemoryJavaCompiler() {
        this.compiler = ToolProvider.getSystemJavaCompiler();
        if (this.compiler == null) {
            throw new IllegalStateException("No system Java compiler available. Use JDK, not JRE.");
        }
        this.fileManager = new InMemoryFileManager(compiler.getStandardFileManager(null, null, null));
        this.compilerOptions = List.of("-Xlint:all");
    }

    public Map<String, byte[]> compile(Map<String, String> sourceFiles) {
        List<InMemorySourceFile> compilationUnits = new ArrayList<>();
        for (var entry : sourceFiles.entrySet()) {
            compilationUnits.add(new InMemorySourceFile(entry.getKey(), entry.getValue()));
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        JavaCompiler.CompilationTask task = compiler.getTask(
            null, fileManager, diagnostics, compilerOptions, null, compilationUnits);

        boolean success = task.call();

        if (!success) {
            List<String> errors = new ArrayList<>();
            for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                if (d.getKind() == Diagnostic.Kind.ERROR) {
                    errors.add(String.format("Line %d: %s", d.getLineNumber(), d.getMessage(null)));
                }
            }
            throw new CompilationFailedException(errors);
        }

        return fileManager.getAllCompiledClasses();
    }

    public ClassLoader getClassLoader(ClassLoader parent) {
        return fileManager.getClassLoader(parent);
    }

    public void clear() {
        fileManager.clear();
    }

    private static class InMemorySourceFile extends SimpleJavaFileObject {
        private final String code;

        InMemorySourceFile(String className, String code) {
            super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.code = code;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return code;
        }
    }

    private static class InMemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
        private final Map<String, InMemoryClassFile> compiledClasses = new ConcurrentHashMap<>();

        InMemoryFileManager(StandardJavaFileManager fileManager) {
            super(fileManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String className,
                                                    JavaFileObject.Kind kind, FileObject sibling) {
            InMemoryClassFile file = new InMemoryClassFile(className);
            compiledClasses.put(className, file);
            return file;
        }

        Map<String, byte[]> getAllCompiledClasses() {
            Map<String, byte[]> result = new HashMap<>();
            for (var entry : compiledClasses.entrySet()) {
                result.put(entry.getKey(), entry.getValue().getBytes());
            }
            return result;
        }

        ClassLoader getClassLoader(ClassLoader parent) {
            return new InMemoryClassLoader(parent, getAllCompiledClasses());
        }

        void clear() {
            compiledClasses.clear();
        }
    }

    private static class InMemoryClassFile extends SimpleJavaFileObject {
        private final ByteArrayOutputStream bos = new ByteArrayOutputStream();

        InMemoryClassFile(String className) {
            super(URI.create("mem:///" + className.replace('.', '/') + Kind.CLASS.extension), Kind.CLASS);
        }

        @Override
        public OutputStream openOutputStream() {
            return bos;
        }

        byte[] getBytes() {
            return bos.toByteArray();
        }
    }

    private static class InMemoryClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        InMemoryClassLoader(ClassLoader parent, Map<String, byte[]> classes) {
            super(parent);
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            byte[] bytes = classes.get(name);
            if (bytes != null) {
                return defineClass(name, bytes, 0, bytes.length);
            }
            return super.findClass(name);
        }
    }
}
