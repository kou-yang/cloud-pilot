package com.cloudpilot.common.base.util;

import lombok.Data;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TreeUtilsTest {

    private final List<Node> nodes = List.of(
            new Node("1", "0", "根"),
            new Node("2", "1", "一级"),
            new Node("3", "1", "一级B"),
            new Node("4", "2", "二级")
    );

    @Test
    void shouldTranslateListToTree() {
        List<Node> roots = TreeUtils.translate(nodes, Node::getId, Node::getParentId);

        assertThat(roots).hasSize(1);
        Node root = roots.get(0);
        assertThat(root.getId()).isEqualTo("1");
        assertThat(root.getChildren()).extracting(Node::getId).containsExactlyInAnyOrder("2", "3");
        assertThat(root.getChildren().stream()
                .filter(child -> "2".equals(child.getId()))
                .findFirst().orElseThrow()
                .getChildren()).extracting(Node::getId).containsExactly("4");
    }

    @Test
    void shouldFindChildrenAndSelf() {
        List<Node> result = TreeUtils.getChildrenAndSelf(nodes, List.of("2"), Node::getId, Node::getParentId);

        assertThat(result).extracting(Node::getId).containsExactlyInAnyOrder("2", "4");
    }

    @Test
    void shouldFindPathFromRootToTarget() {
        List<Node> path = TreeUtils.getPathFromList(nodes, "4", Node::getId, Node::getParentId);

        assertThat(path).extracting(Node::getId).containsExactly("1", "2", "4");
    }

    @Test
    void shouldBuildFullPathToIdMap() {
        Map<String, String> pathMap = TreeUtils.buildFullPath2IdMap(
                nodes, Node::getId, Node::getParentId, Node::getName, "0", "/");

        assertThat(pathMap).containsEntry("根", "1")
                .containsEntry("根/一级", "2")
                .containsEntry("根/一级/二级", "4");
    }

    @Data
    static class Node {

        private final String id;
        private final String parentId;
        private final String name;
        private List<Node> children = new ArrayList<>();
    }
}
