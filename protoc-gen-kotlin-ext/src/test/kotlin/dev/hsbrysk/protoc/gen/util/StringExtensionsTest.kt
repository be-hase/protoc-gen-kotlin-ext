package dev.hsbrysk.protoc.gen.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class StringExtensionsTest {
    @Test
    fun pascalCase() {
        assertThat("".pascalCase()).isEqualTo("")
        assertThat("hoge-bar".pascalCase()).isEqualTo("HogeBar")
        assertThat("hoge_bar".pascalCase()).isEqualTo("HogeBar")
        assertThat("Hoge-Bar".pascalCase()).isEqualTo("HogeBar")
        assertThat("Hoge_Bar".pascalCase()).isEqualTo("HogeBar")
        // Non-ASCII characters are word separators, like protoc-gen-java.
        assertThat("あ-_い".pascalCase()).isEqualTo("")
        assertThat("café_bar".pascalCase()).isEqualTo("CafBar")
        // A trailing `_` is appended if the input ends with `#`, like protoc-gen-java.
        assertThat("hoge#".pascalCase()).isEqualTo("Hoge_")
        assertThat("k8s_cluster".pascalCase()).isEqualTo("K8SCluster")
        assertThat("hoge.bar-fuga".pascalCase()).isEqualTo("HogeBarFuga")
    }

    @Test
    fun camelCase() {
        assertThat("".camelCase()).isEqualTo("")
        assertThat("hoge-bar".camelCase()).isEqualTo("hogeBar")
        assertThat("hoge_bar".camelCase()).isEqualTo("hogeBar")
        assertThat("Hoge-Bar".camelCase()).isEqualTo("hogeBar")
        assertThat("Hoge_Bar".camelCase()).isEqualTo("hogeBar")
        assertThat("あ-_い".camelCase()).isEqualTo("")
        assertThat("_hoge".camelCase()).isEqualTo("Hoge")
        assertThat("K8s_cluster".camelCase()).isEqualTo("k8SCluster")
    }
}
