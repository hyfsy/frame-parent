package io.github.hyfsy.frame.examples.service3.enhance;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import io.github.hyfsy.frame.common.enhance.EnhanceListener;
import io.github.hyfsy.frame.common.enhance.EnhanceMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An {@link EnhanceListener} that validates class and method dependencies before enhancement.
 *
 * <p>This listener performs dependency checking to ensure that:
 * <ul>
 *   <li>Target classes exist on the classpath</li>
 *   <li>Argument types are valid classes</li>
 *   <li>Methods/constructors with matching signatures exist</li>
 * </ul>
 *
 * <p><b>Configuration:</b>
 * <pre>
 * // Set which classes/packages should be checked
 * listener.setSupported(Set.of("com.example.MyClass"));
 * listener.setSupportedPackage(Set.of("com.example.service"));
 *
 * // Set which classes/packages should be skipped during validation
 * listener.setSkipped(Set.of("com.example.MyClass#myMethod"));
 * listener.setSkippedPackage(Set.of("com.example.external"));
 *
 * // Control error handling behavior
 * listener.setThrowException(true); // throw exception on validation failure
 * </pre>
 *
 * <p><b>Skipping patterns:</b>
 * <ul>
 *   <li>Class: {@code com.example.MyClass}</li>
 *   <li>Method: {@code com.example.MyClass#myMethod}</li>
 *   <li>Method with signature: {@code com.example.MyClass#myMethod(java.lang.String,int)}</li>
 * </ul>
 *
 * @see EnhanceListener
 */
public class CheckDependenciesEnhanceListener implements EnhanceListener {

    /** Set of fully qualified class names that should be validated */
    private Set<String> supported = new LinkedHashSet<>();

    /** Set of package prefixes that should be validated (e.g., "com.example.service") */
    private Set<String> supportedPackage = new LinkedHashSet<>();

    /**
     * Set of patterns to skip during validation.
     * Formats: "className" or "className#methodName" or "className#methodName(argType1,argType2,...)"
     */
    private Set<String> skipped = new LinkedHashSet<>();

    /** Set of package prefixes that should be skipped during validation */
    private Set<String> skippedPackage = new LinkedHashSet<>();

    /**
     * Whether to throw an exception when validation fails.
     * If false, errors are only logged.
     */
    private boolean throwException = true;

    /**
     * Cache for already loaded classes to avoid repeated Class.forName calls.
     * Key: fully qualified class name, Value: Class object
     */
    private final Map<String, Class<?>> classCache = new HashMap<>();

    /**
     * Called when an enhancement is about to be applied.
     * Validates all classes and methods in the enhancement configuration.
     *
     * @param enhance the enhancement configuration to validate
     */
    @Override
    public void onEnhance(Enhance enhance) {
        CheckReporter reporter = new CheckReporter(throwException);
        for (EnhanceClass enhanceClass : enhance.getEnhanceClasses()) {
            if (needCheck(enhanceClass)) {
                checkClass(enhanceClass, reporter);
            }
        }
        reporter.report();
    }

    protected void checkClass(EnhanceClass enhanceClass, CheckReporter checkReporter) {
        String className = enhanceClass.getClassName();
        Class<?> clazz = loadClass(className);
        if (clazz == null) {
            checkReporter.add("class " + className + " not found");
            return;
        }
        for (EnhanceMethod enhanceMethod : enhanceClass.getEnhanceMethods()) {
            checkMethod(clazz, enhanceMethod, checkReporter);
        }
    }

    protected void checkMethod(Class<?> clazz, EnhanceMethod enhanceMethod, CheckReporter checkReporter) {
        String className = clazz.getName();
        String methodName = enhanceMethod.getName();

        // Check if method/class should be skipped
        if (shouldSkip(className, methodName, enhanceMethod.getArgumentTypeNames())) {
            return;
        }

        String methodString = buildMethodString(className, methodName, enhanceMethod.getArgumentTypeNames());

        // Validate and load argument types
        Class<?>[] argTypes = loadArgumentTypes(enhanceMethod.getArgumentTypeNames(), methodString, checkReporter);
        if (argTypes == null && enhanceMethod.getArgumentTypeNames() != null) {
            return; // Error already reported by loadArgumentTypes
        }

        // Check if method exists
        if (!methodExist(clazz, methodName, argTypes)) {
            checkReporter.add("method " + methodString + " not found");
        }
    }

    /**
     * Checks if a method should be skipped based on the configured skip patterns.
     *
     * <p>Checks are performed in order:
     * <ol>
     *   <li>Exact class#method match (e.g., "com.example.MyClass#myMethod")</li>
     *   <li>Exact signature match if arguments provided (e.g., "com.example.MyClass#myMethod(String,int)")</li>
     * </ol>
     *
     * @param className the fully qualified class name
     * @param methodName the method name to check
     * @param argumentTypeNames the argument type names (null if no signature check needed)
     * @return true if the method should be skipped, false otherwise
     */
    private boolean shouldSkip(String className, String methodName, String[] argumentTypeNames) {
        // Check exact class#method match
        if (skipped.contains(className + "#" + methodName)) {
            return true;
        }

        // Check exact class#method(argTypes) match if argument types are specified
        if (argumentTypeNames != null) {
            String methodSignature = className + "#" + methodName + "(" + String.join(",", argumentTypeNames) + ")";
            if (skipped.contains(methodSignature)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Builds a string representation of a method signature for error reporting.
     * Format: className#methodName(argType1,argType2,...) or className#methodName(*) if no args specified
     *
     * @param className the fully qualified class name
     * @param methodName the method name
     * @param argumentTypeNames the argument type names (null results in "*" placeholder)
     * @return a formatted string representation of the method signature
     */
    private String buildMethodString(String className, String methodName, String[] argumentTypeNames) {
        String args = (argumentTypeNames == null) ? "*" : String.join(",", argumentTypeNames);
        return className + "#" + methodName + "(" + args + ")";
    }

    /**
     * Loads argument types from their class names and validates each type exists.
     *
     * <p>Returns empty array on failure to indicate validation error while
     * ensuring the calling code can distinguish between "no args" (null) and
     * "validation failed" (empty array).
     *
     * @param argumentTypeNames the array of fully qualified class names for arguments
     * @param methodString the method signature string for error messages
     * @param checkReporter the reporter to record validation errors
     * @return Array of Class objects, null if no arguments specified, empty array on failure
     */
    private Class<?>[] loadArgumentTypes(String[] argumentTypeNames, String methodString, CheckReporter checkReporter) {
        if (argumentTypeNames == null) {
            return null;
        }

        Class<?>[] argTypes = new Class<?>[argumentTypeNames.length];
        for (int i = 0; i < argumentTypeNames.length; i++) {
            String argumentTypeName = argumentTypeNames[i];
            Class<?> argType = loadClass(argumentTypeName);
            if (argType == null) {
                checkReporter.add("method " + methodString + " argument type " + argumentTypeName + " not found");
                return new Class<?>[0];
            }
            argTypes[i] = argType;
        }
        return argTypes;
    }

    /**
     * Loads a class by its fully qualified name with caching support.
     *
     * <p>This method:
     * <ol>
     *   <li>Checks the cache first for performance</li>
     *   <li>Handles primitive types directly</li>
     *   <li>Uses Class.forName for regular classes</li>
     *   <li>Caches successful results for future lookups</li>
     * </ol>
     *
     * @param className the fully qualified class name to load
     * @return the Class object, or null if the class is not found
     */
    private Class<?> loadClass(String className) {
        // Check cache first to avoid repeated Class.forName calls
        Class<?> cached = classCache.get(className);
        if (cached != null) {
            return cached;
        }

        // Handle primitive types directly (cannot use Class.forName for primitives)
        Class<?> primitive = getPrimitiveType(className);
        if (primitive != null) {
            classCache.put(className, primitive);
            return primitive;
        }

        // Load class using Class.forName
        try {
            Class<?> clazz = Class.forName(className);
            classCache.put(className, clazz);
            return clazz;
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    /**
     * Maps a primitive type name to its corresponding Class object.
     *
     * <p>Handles all eight Java primitive types plus void.
     *
     * @param name the primitive type name (e.g., "int", "boolean", "void")
     * @return the primitive Class object, or null if not a primitive type
     */
    private Class<?> getPrimitiveType(String name) {
        switch (name) {
            case "boolean": return boolean.class;
            case "byte": return byte.class;
            case "char": return char.class;
            case "short": return short.class;
            case "int": return int.class;
            case "long": return long.class;
            case "float": return float.class;
            case "double": return double.class;
            case "void": return void.class;
            default: return null;
        }
    }

    /**
     * Sets the set of fully qualified class names that should be validated.
     * Null values are replaced with an empty set.
     *
     * @param skipped the set of class/method patterns to skip
     */
    public void setSkipped(Set<String> skipped) {
        this.skipped = skipped != null ? skipped : new LinkedHashSet<>();
    }

    /**
     * Sets the set of package prefixes that should be skipped during validation.
     * Any class whose name starts with one of these prefixes will be skipped.
     * Null values are replaced with an empty set.
     *
     * @param skippedPackage the set of package prefixes to skip
     */
    public void setSkippedPackage(Set<String> skippedPackage) {
        this.skippedPackage = skippedPackage != null ? skippedPackage : new LinkedHashSet<>();
    }

    /**
     * Sets the set of fully qualified class names that should be validated.
     * Only classes in this set (or matching a package in supportedPackage) will be checked.
     * Null values are replaced with an empty set.
     *
     * @param supported the set of supported class names
     */
    public void setSupported(Set<String> supported) {
        this.supported = supported != null ? supported : new LinkedHashSet<>();
    }

    /**
     * Sets the set of package prefixes that should be validated.
     * Any class whose name starts with one of these prefixes will be checked.
     * Null values are replaced with an empty set.
     *
     * @param supportedPackage the set of supported package prefixes
     */
    public void setSupportedPackage(Set<String> supportedPackage) {
        this.supportedPackage = supportedPackage != null ? supportedPackage : new LinkedHashSet<>();
    }

    /**
     * Sets whether to throw an exception when validation fails.
     * If false, errors are only logged without throwing.
     *
     * @param throwException true to throw exception on failure, false to only log
     */
    public void setThrowException(boolean throwException) {
        this.throwException = throwException;
    }

    /**
     * Determines whether a given class should be validated based on configuration.
     *
     * <p>A class is checked if it matches the supported criteria (exact match or package prefix)
     * AND does not match the skipped criteria.
     *
     * @param enhanceClass the enhance class configuration to evaluate
     * @return true if the class should be validated, false otherwise
     */
    private boolean needCheck(EnhanceClass enhanceClass) {
        String className = enhanceClass.getClassName();

        boolean isSupported = supported.contains(className) ||
                              supportedPackage.stream().anyMatch(className::startsWith);

        boolean isSkipped = skipped.contains(className) ||
                            skippedPackage.stream().anyMatch(className::startsWith);

        return isSupported && !isSkipped;
    }

    /**
     * Check if a method exists in the given class
     * @param clazz The class to search in
     * @param methodName The method name to find
     * @param argTypes The argument types (null for any signature)
     * @return true if the method exists
     */
    private boolean methodExist(Class<?> clazz, String methodName, Class<?>[] argTypes) {
        // Static initializer always exists
        if (EnhanceMethod.STATIC_INITIALIZER.equals(methodName)) {
            return true;
        }

        // Check constructor
        if (EnhanceMethod.CONSTRUCTOR.equals(methodName)) {
            return constructorExist(clazz, argTypes);
        }

        // Check regular method
        return argTypes == null ?
                methodNameExist(clazz, methodName) :
                methodWithArgsExist(clazz, methodName, argTypes);
    }

    /**
     * Checks if a constructor with the given argument types exists in the class.
     *
     * <p>Search strategy:
     * <ul>
     *   <li>If argTypes is null: returns true if class has any constructor</li>
     *   <li>If argTypes is specified: checks for exact signature match (public then declared)</li>
     * </ul>
     *
     * @param clazz the class to search in
     * @param argTypes the constructor argument types (null for "any constructor")
     * @return true if a matching constructor exists
     */
    private boolean constructorExist(Class<?> clazz, Class<?>[] argTypes) {
        if (argTypes == null) {
            // Any constructor exists if the class has at least one constructor
            return clazz.getDeclaredConstructors().length > 0;
        }

        try {
            // Try public constructor first
            clazz.getConstructor(argTypes);
            return true;
        } catch (NoSuchMethodException e) {
            // Try declared constructor (may be non-public)
            try {
                clazz.getDeclaredConstructor(argTypes);
                return true;
            } catch (NoSuchMethodException ignored) {
                return false;
            }
        }
    }

    /**
     * Checks if a method with the exact name and argument types exists.
     *
     * <p>Search strategy:
     * <ol>
     *   <li>Check public methods via getMethod()</li>
     *   <li>If not found, walk up the class hierarchy checking declared methods</li>
     *   <li>Stops at Object class (Java standard library methods not checked)</li>
     * </ol>
     *
     * @param clazz the class to search in
     * @param methodName the method name to find
     * @param argTypes the exact argument types for signature matching
     * @return true if a method with matching signature exists
     */
    private boolean methodWithArgsExist(Class<?> clazz, String methodName, Class<?>[] argTypes) {
        // Check public methods first (includes inherited public methods)
        try {
            clazz.getMethod(methodName, argTypes);
            return true;
        } catch (NoSuchMethodException e) {
            // Check declared methods in the class hierarchy (excluding Object.class)
            Class<?> current = clazz;
            while (current != null && current != Object.class) {
                try {
                    current.getDeclaredMethod(methodName, argTypes);
                    return true;
                } catch (NoSuchMethodException ignored) {
                    current = current.getSuperclass();
                }
            }
            return false;
        }
    }

    /**
     * Checks if any method with the given name exists (ignoring argument types).
     *
     * <p>Search strategy:
     * <ol>
     *   <li>Check all public methods via getMethods()</li>
     *   <li>Walk up the class hierarchy checking declared methods</li>
     *   <li>Stops at Object class</li>
     * </ol>
     *
     * @param clazz the class to search in
     * @param methodName the method name to find
     * @return true if any method with the given name exists
     */
    private boolean methodNameExist(Class<?> clazz, String methodName) {
        // Check public methods (includes inherited)
        for (Method method : clazz.getMethods()) {
            if (method.getName().equals(methodName)) {
                return true;
            }
        }

        // Check declared methods in class hierarchy (excluding Object.class)
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(methodName)) {
                    return true;
                }
            }
            current = current.getSuperclass();
        }
        return false;
    }

    /**
     * A reporter that collects validation errors and reports them at the end.
     *
     * <p>This collector delays error reporting until all checks are complete,
     * providing a comprehensive list of all validation failures in a single report.
     */
    protected static class CheckReporter {

        private static final Logger LOG = LoggerFactory.getLogger(CheckReporter.class);

        /** Whether to throw an exception when reporting errors */
        private final boolean throwException;

        /** List of error messages collected during validation */
        private List<String> texts;

        /**
         * Creates a new reporter.
         *
         * @param throwException whether to throw an exception when errors are reported
         */
        public CheckReporter(boolean throwException) {
            this.throwException = throwException;
        }

        /**
         * Adds an error message to the report.
         *
         * @param text the error message to add
         */
        public void add(String text) {
            if (texts == null) {
                texts = new ArrayList<>();
            }
            texts.add(text);
        }

        /**
         * Reports all collected errors.
         *
         * <p>Logs all errors and optionally throws an exception if configured to do so.
         * Empty or null error lists result in no action.
         *
         * @throws IllegalStateException if throwException is true and errors exist
         */
        public void report() {
            if (texts != null && !texts.isEmpty()) {
                StringBuilder sb = new StringBuilder("Enhance class check failed: \n");
                for (String text : texts) {
                    sb.append("- ").append(text).append("\n");
                }
                // Remove trailing newline for cleaner output
                if (sb.charAt(sb.length() - 1) == '\n') {
                    sb.setLength(sb.length() - 1);
                }
                LOG.error(sb.toString());
                if (throwException) {
                    throw new IllegalStateException("Enhance class check failed");
                }
            }
        }
    }
}
