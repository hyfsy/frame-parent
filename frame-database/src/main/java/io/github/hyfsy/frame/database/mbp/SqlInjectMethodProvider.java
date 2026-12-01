
package io.github.hyfsy.frame.database.mbp;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;

import java.util.List;

public interface SqlInjectMethodProvider {

    List<AbstractMethod> getMethodList();

}
