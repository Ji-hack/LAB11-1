<?php
/**
 * Generic CRUD contract for data-access objects.
 */
interface IDao {
    public function create(object $entity): void;
    public function update(object $entity): void;
    public function delete(object $entity): void;
    public function findById(int $id): ?object;
    public function findAll(): array;
}
?>
