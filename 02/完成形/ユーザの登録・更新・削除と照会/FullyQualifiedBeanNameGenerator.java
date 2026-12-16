package org.example.cqrsesbooksamples.chapter02.config;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;

// ▶ アプリ起動時に、Spring が部品に付ける既定名を決める
/**
 * 同名クラスが複数パッケージに存在しても Bean 名が衝突しないよう、
 * 完全修飾クラス名を Bean 名として使う。
 */
public class FullyQualifiedBeanNameGenerator extends AnnotationBeanNameGenerator {
    // ▶ @Override：親の buildDefaultBeanName を上書きする印。完全修飾名を返す
    @Override
    protected String buildDefaultBeanName(BeanDefinition definition) {
        return definition.getBeanClassName();
    }
}
