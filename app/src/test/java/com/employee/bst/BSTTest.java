package com.employee.bst;

import com.employee.bst.datastructure.BST;
import com.employee.bst.datastructure.BSTImpl;
import com.employee.bst.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for BST implementation.
 * Covers insertion, search, deletion, and all three traversals.
 */
class BSTTest {
    private BST bst;

    @BeforeEach
    void setUp() {
        bst = new BSTImpl();
    }

    @Nested
    @DisplayName("Basic Operations")
    class BasicOperations {
        @Test
        @DisplayName("Empty tree has size 0")
        void emptyTreeSizeZero() {
            assertEquals(0, bst.size());
            assertTrue(bst.isEmpty());
        }

        @Test
        @DisplayName("Insert increases size")
        void insertIncreasesSize() {
            bst.insert(new Employee(10));
            assertEquals(1, bst.size());
            assertFalse(bst.isEmpty());
        }

        @Test
        @DisplayName("Insert duplicate returns false and does not increase size")
        void insertDuplicateNoSizeChange() {
            assertTrue(bst.insert(new Employee(10)));
            assertFalse(bst.insert(new Employee(10)));
            assertEquals(1, bst.size());
        }

        @Test
        @DisplayName("Insert null throws exception")
        void insertNullThrows() {
            assertThrows(IllegalArgumentException.class, () -> bst.insert(null));
        }

        @Test
        @DisplayName("Search in empty tree returns null")
        void searchEmptyReturnsNull() {
            assertNull(bst.search(10));
        }

        @Test
        @DisplayName("Search finds existing employee")
        void searchFindsExisting() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));

            assertNotNull(bst.search(10));
            assertNotNull(bst.search(5));
            assertNotNull(bst.search(15));
            assertEquals(10, bst.search(10).getId());
        }

        @Test
        @DisplayName("Search returns null for non-existent")
        void searchNotFoundReturnsNull() {
            bst.insert(new Employee(10));
            assertNull(bst.search(5));
            assertNull(bst.search(15));
        }
    }

    @Nested
    @DisplayName("Deletion")
    class Deletion {
        @Test
        @DisplayName("Delete from empty tree returns false")
        void deleteEmptyReturnsFalse() {
            assertFalse(bst.delete(10));
        }

        @Test
        @DisplayName("Delete non-existent returns false")
        void deleteNonExistentReturnsFalse() {
            bst.insert(new Employee(10));
            assertFalse(bst.delete(5));
            assertEquals(1, bst.size());
        }

        @Test
        @DisplayName("Delete leaf node")
        void deleteLeafNode() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));

            assertTrue(bst.delete(5));
            assertEquals(2, bst.size());
            assertNull(bst.search(5));
            assertNotNull(bst.search(10));
            assertNotNull(bst.search(15));
        }

        @Test
        @DisplayName("Delete node with one child (left)")
        void deleteNodeWithLeftChild() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(3));

            assertTrue(bst.delete(5));
            assertEquals(2, bst.size());
            assertNull(bst.search(5));
            assertNotNull(bst.search(3));
            assertNotNull(bst.search(10));
        }

        @Test
        @DisplayName("Delete node with one child (right)")
        void deleteNodeWithRightChild() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(15));
            bst.insert(new Employee(20));

            assertTrue(bst.delete(15));
            assertEquals(2, bst.size());
            assertNull(bst.search(15));
            assertNotNull(bst.search(10));
            assertNotNull(bst.search(20));
        }

        @Test
        @DisplayName("Delete node with two children")
        void deleteNodeWithTwoChildren() {
            //       10
            //      /  \
            //     5    15
            //    / \  / \
            //   3  7 12 20
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));
            bst.insert(new Employee(7));
            bst.insert(new Employee(12));
            bst.insert(new Employee(20));

            assertTrue(bst.delete(10)); // Delete root with two children
            assertEquals(6, bst.size());
            assertNull(bst.search(10));
            // Inorder successor (12) should replace root
            assertNotNull(bst.search(12));
            assertNotNull(bst.search(5));
            assertNotNull(bst.search(15));
        }

        @Test
        @DisplayName("Delete root with only left subtree")
        void deleteRootWithLeftOnly() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(3));

            assertTrue(bst.delete(10));
            assertEquals(2, bst.size());
            assertNull(bst.search(10));
            assertNotNull(bst.search(5));
            assertNotNull(bst.search(3));
        }

        @Test
        @DisplayName("Deleting root with two children keeps BST valid and decrements size once")
        void deleteRootWithTwoChildrenKeepsBstValid() {
            //       10
            //      /  \
            //     5    15
            //    / \  / \
            //   3  7 12 20
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));
            bst.insert(new Employee(7));
            bst.insert(new Employee(12));
            bst.insert(new Employee(20));

            assertTrue(bst.delete(10));
            assertEquals(6, bst.size()); // Exactly one decrement for the whole operation.
            assertNull(bst.search(10));
            assertNotNull(bst.search(12)); // Inorder successor took the root's place.

            // Remaining employees are still sorted and fully searchable.
            assertEquals(List.of(3, 5, 7, 12, 15, 20),
                bst.inorderTraversal().stream().map(Employee::getId).toList());
        }
    }

    @Nested
    @DisplayName("Inorder Traversal (Sorted)")
    class InorderTraversal {
        @Test
        @DisplayName("Inorder of empty tree is empty list")
        void inorderEmpty() {
            assertTrue(bst.inorderTraversal().isEmpty());
        }

        @Test
        @DisplayName("Inorder returns sorted ascending")
        void inorderSorted() {
            // Insert in random order
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));
            bst.insert(new Employee(7));
            bst.insert(new Employee(12));
            bst.insert(new Employee(20));

            List<Employee> inorder = bst.inorderTraversal();
            assertEquals(7, inorder.size());

            // Verify sorted ascending
            for (int i = 1; i < inorder.size(); i++) {
                assertTrue(inorder.get(i - 1).getId() < inorder.get(i).getId(),
                    "Inorder should be sorted: " + inorder.get(i - 1).getId() + " < " + inorder.get(i).getId());
            }

            // Verify exact order
            assertEquals(List.of(3, 5, 7, 10, 12, 15, 20),
                inorder.stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("Inorder single element")
        void inorderSingle() {
            bst.insert(new Employee(42));
            assertEquals(List.of(42), bst.inorderTraversal().stream().map(Employee::getId).toList());
        }
    }

    @Nested
    @DisplayName("Preorder Traversal (Root-Left-Right)")
    class PreorderTraversal {
        @Test
        @DisplayName("Preorder empty tree")
        void preorderEmpty() {
            assertTrue(bst.preorderTraversal().isEmpty());
        }

        @Test
        @DisplayName("Preorder visits root first")
        void preorderRootFirst() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));

            List<Employee> preorder = bst.preorderTraversal();
            assertEquals(10, preorder.get(0).getId()); // Root first
        }

        @Test
        @DisplayName("Preorder full tree")
        void preorderFull() {
            //       10
            //      /  \
            //     5    15
            //    / \  / \
            //   3  7 12 20
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));
            bst.insert(new Employee(7));
            bst.insert(new Employee(12));
            bst.insert(new Employee(20));

            List<Employee> preorder = bst.preorderTraversal();
            assertEquals(List.of(10, 5, 3, 7, 15, 12, 20),
                preorder.stream().map(Employee::getId).toList());
        }
    }

    @Nested
    @DisplayName("Postorder Traversal (Left-Right-Root)")
    class PostorderTraversal {
        @Test
        @DisplayName("Postorder empty tree")
        void postorderEmpty() {
            assertTrue(bst.postorderTraversal().isEmpty());
        }

        @Test
        @DisplayName("Postorder visits root last")
        void postorderRootLast() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));

            List<Employee> postorder = bst.postorderTraversal();
            assertEquals(10, postorder.get(postorder.size() - 1).getId()); // Root last
        }

        @Test
        @DisplayName("Postorder full tree")
        void postorderFull() {
            //       10
            //      /  \
            //     5    15
            //    / \  / \
            //   3  7 12 20
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));
            bst.insert(new Employee(7));
            bst.insert(new Employee(12));
            bst.insert(new Employee(20));

            List<Employee> postorder = bst.postorderTraversal();
            assertEquals(List.of(3, 7, 5, 12, 20, 15, 10),
                postorder.stream().map(Employee::getId).toList());
        }
    }

    @Nested
    @DisplayName("Tree Properties")
    class TreeProperties {
        @Test
        @DisplayName("Height of empty tree is -1")
        void heightEmpty() {
            assertEquals(-1, bst.height());
        }

        @Test
        @DisplayName("Height of single node is 0")
        void heightSingle() {
            bst.insert(new Employee(10));
            assertEquals(0, bst.height());
        }

        @Test
        @DisplayName("Height of balanced tree")
        void heightBalanced() {
            //       10
            //      /  \
            //     5    15
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            assertEquals(1, bst.height());
        }

        @Test
        @DisplayName("Min returns smallest ID")
        void minReturnsSmallest() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));
            assertEquals(3, bst.min());
        }

        @Test
        @DisplayName("Max returns largest ID")
        void maxReturnsLargest() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(20));
            assertEquals(20, bst.max());
        }

        @Test
        @DisplayName("Min/Max return -1 for empty tree")
        void minMaxEmpty() {
            assertEquals(-1, bst.min());
            assertEquals(-1, bst.max());
        }

        @Test
        @DisplayName("Clear removes all nodes")
        void clearRemovesAll() {
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.clear();
            assertEquals(0, bst.size());
            assertTrue(bst.isEmpty());
            assertNull(bst.search(10));
        }
    }

    @Nested
    @DisplayName("Persistence Helpers")
    class PersistenceHelpers {
        @Test
        @DisplayName("getAllIds returns preorder IDs (root, left, right)")
        void getAllIdsPreorder() {
            //       10
            //      /  \
            //     5    15
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));

            var ids = ((BSTImpl) bst).getAllIds();
            assertEquals(List.of(10, 5, 15), ids);
            assertEquals(List.of(10, 5, 15),
                bst.preorderTraversal().stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("buildFromIds reconstructs tree")
        void buildFromIdsReconstructs() {
            var ids = List.of(10, 5, 15, 3, 7);
            ((BSTImpl) bst).buildFromIds(ids);

            assertEquals(5, bst.size());
            assertEquals(List.of(3, 5, 7, 10, 15),
                bst.inorderTraversal().stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("save/reload via preorder IDs preserves the exact tree shape")
        void saveReloadPreservesShape() {
            // A shape that sorting would destroy: the left child has its own
            // left child, so inserting sorted IDs would right-skew the tree.
            //       10
            //      /  \
            //     5    15
            //    /
            //   3
            bst.insert(new Employee(10));
            bst.insert(new Employee(5));
            bst.insert(new Employee(15));
            bst.insert(new Employee(3));

            BSTImpl original = (BSTImpl) bst;
            List<Integer> savedIds = original.getAllIds();
            assertEquals(List.of(10, 5, 3, 15), savedIds);

            BSTImpl reloaded = new BSTImpl();
            reloaded.buildFromIds(savedIds); // Simulates storage.save() -> storage.load().

            assertEquals(original.size(), reloaded.size());
            assertEquals(original.height(), reloaded.height()); // Same shape, not right-skewed.
            assertEquals(original.preorderTraversal().stream().map(Employee::getId).toList(),
                reloaded.preorderTraversal().stream().map(Employee::getId).toList());
            assertEquals(original.inorderTraversal().stream().map(Employee::getId).toList(),
                reloaded.inorderTraversal().stream().map(Employee::getId).toList());
            assertEquals(original.postorderTraversal().stream().map(Employee::getId).toList(),
                reloaded.postorderTraversal().stream().map(Employee::getId).toList());

            // Sanity check: a sorted rebuild of the same IDs would be right-skewed.
            BSTImpl sortedRebuild = new BSTImpl();
            sortedRebuild.buildFromIds(List.of(3, 5, 10, 15));
            assertEquals(3, sortedRebuild.height());
            assertTrue(reloaded.height() < sortedRebuild.height());
        }
    }
}