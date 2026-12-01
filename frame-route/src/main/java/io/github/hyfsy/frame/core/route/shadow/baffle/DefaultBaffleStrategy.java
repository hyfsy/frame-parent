package io.github.hyfsy.frame.core.route.shadow.baffle;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.mock.script.ScriptEvaluator;
import io.github.hyfsy.frame.core.route.mock.script.ScriptManager;

import java.net.URI;
import java.net.URL;
import java.util.Map;

public class DefaultBaffleStrategy implements BaffleStrategy {

    public boolean isFixMock(BaffleConfig baffleConfig) {
        return Type.fix_mock.name().equals(baffleConfig.getType());
    }

    public boolean isMock(BaffleConfig baffleConfig) {
        return Type.mock.name().equals(baffleConfig.getType());
    }

    public boolean isForward(BaffleConfig baffleConfig) {
        return Type.forward.name().equals(baffleConfig.getType());
    }

    public boolean isWhiteList(BaffleConfig baffleConfig) {
        return Type.white.name().equals(baffleConfig.getType());
    }

    @Override
    public BaffleResult process(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws BaffleException {
        try {
            if (Type.fix_mock.name().equals(baffleConfig.getType())) {
                String mockContent = baffleConfig.getMockContent();
                if (mockContent == null || mockContent.trim().isEmpty()) {
                    return BaffleResult.CONTINUE;
                }
                Object value = processFixMock(baffleConfig, baffleArgs);
                ProcessCallback processCallback = baffleArgs.getProcessCallback();
                if (processCallback != null) {
                    value = processCallback.call(value);
                }
                return new BaffleResult(value);
            }
            else if (Type.mock.name().equals(baffleConfig.getType())) {
                String mockContent = baffleConfig.getMockContent();
                if (mockContent == null) {
                    return BaffleResult.CONTINUE;
                }
                Object value = processMock(baffleConfig, baffleArgs);
                ProcessCallback processCallback = baffleArgs.getProcessCallback();
                if (processCallback != null) {
                    value = processCallback.call(value);
                }
                return new BaffleResult(value);
            }
            else if (Type.forward.name().equals(baffleConfig.getType())) {
                if (baffleConfig.getForwarding() == null || baffleConfig.getForwarding().trim().isEmpty()) {
                    return BaffleResult.CONTINUE;
                }
                processForward(baffleConfig, baffleArgs);
                ForwardCallback forwardCallback = baffleArgs.getForwardCallback();
                if (forwardCallback != null) {
                    forwardCallback.forward(baffleConfig.getForwarding().trim());
                }
                return BaffleResult.CONTINUE;
            }
            else if (Type.white.name().equals(baffleConfig.getType())) {
                processWhiteList(baffleConfig, baffleArgs);
                return BaffleResult.CONTINUE;
            }
            return BaffleResult.CONTINUE;
        }
        catch (BaffleException e) {
            throw e;
        }
        catch (Throwable e) {
            return BaffleResult.CONTINUE;
        }
    }

    @Override
    public BaffleResult processAsync(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws BaffleException {
        return process(baffleConfig, baffleArgs);
    }

    protected Object processFixMock(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
        String mockContent = baffleConfig.getMockContent();
        return JSON.parseObject(mockContent.trim(), baffleArgs.getReturnType());
    }

    protected Object processMock(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
        String mockContent = baffleConfig.getMockContent().trim();
        ClassLoader classLoader = baffleArgs.getClassLoader();
        Map<String, Object> arguments = baffleArgs.getArguments();
        String mockType = baffleConfig.getMockType();
        if (mockType == null || mockType.trim().isEmpty()) {
            mockType = "bsh";
        }
        ScriptEvaluator scriptEvaluator = ScriptManager.getInstance().getScriptEvaluator(mockType);
        return scriptEvaluator.evaluate(classLoader, mockContent, arguments);
    }

    protected void processForward(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
        Map<String, Object> arguments = baffleArgs.getArguments();
        String forwardingUrl = baffleConfig.getForwarding().trim();
        Object request = arguments.get(BaffleArgs.Key.REQUEST);
        String method = (String) arguments.get(BaffleArgs.Key.METHOD);
        if (request != null) {
            try {
                Reflect.on(request).set(method, new URI(forwardingUrl));
            } catch (Exception e) {
                Reflect.on(request).set(method, new URL(forwardingUrl));
            }
        }
    }

    protected void processWhiteList(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws BaffleException {
        if (baffleConfig.isBlocked()) {
            Map<String, Object> arguments = baffleArgs.getArguments();
            Boolean isInterface = (Boolean) arguments.get(BaffleArgs.Key.IS_INTERFACE);
            if (isInterface != null && isInterface) {
                String className = (String) arguments.get(BaffleArgs.Key.CLASS);
                String methodName = (String) arguments.get(BaffleArgs.Key.METHOD);
                throw new BlockedBaffleException("interface [" + className + "#" + methodName + "] is not allowed in WhiteList.");
            }
            else {
                String url = (String) arguments.get(BaffleArgs.Key.URL);
                throw new BlockedBaffleException("url [" + url + "] is not allowed in WhiteList.");
            }
        }
    }

    private static enum Type {
        fix_mock, //
        mock, //
        forward, //
        white, //
        ;
    }
}
