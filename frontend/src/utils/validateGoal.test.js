import { describe, expect, it } from 'vitest';
import { validateGoal } from './validateGoal.js';

const validSkill = { type: 'SKILL', target: 'Attack', targetValue: 70, xpPerHour: '', notes: '' };
const validItem = { type: 'ITEM', target: 'Abyssal whip', targetValue: 1, xpPerHour: '', notes: '' };

describe('validateGoal', () => {
    describe('valid goals', () => {
        it('accepts a valid skill goal', () => {
            expect(validateGoal(validSkill)).toEqual({});
        });

        it('accepts a valid item goal', () => {
            expect(validateGoal(validItem)).toEqual({});
        });

        it('accepts numbers typed into form inputs as strings', () => {
            expect(validateGoal({ ...validSkill, targetValue: '70', xpPerHour: '50000' })).toEqual({});
        });

        it('allows item quantities above 99', () => {
            expect(validateGoal({ ...validItem, targetValue: 1000 })).toEqual({});
        });
    });

    describe('target', () => {
        it('asks for a skill when a skill goal has no target', () => {
            expect(validateGoal({ ...validSkill, target: '' }).target).toBe('Choose a skill');
        });

        it('asks for an item name when an item goal has no target', () => {
            expect(validateGoal({ ...validItem, target: '' }).target).toBe('Enter an item name');
        });

        it('treats a blank target as missing', () => {
            expect(validateGoal({ ...validItem, target: '   ' }).target).toBe('Enter an item name');
        });

        it('rejects a skill that is not in the list', () => {
            expect(validateGoal({ ...validSkill, target: 'Cooking Mastery' }).target).toBe('Unknown skill');
        });
    });

    describe('target value', () => {
        it.each([
            ['empty', ''],
            ['zero', 0],
            ['negative', -5],
            ['a decimal', 2.5],
            ['not a number', 'abc'],
        ])('rejects a value that is %s', (_label, targetValue) => {
            expect(validateGoal({ ...validSkill, targetValue }).targetValue)
                .toBe('Must be a whole number of at least 1');
        });

        it('rejects a skill level above 99', () => {
            expect(validateGoal({ ...validSkill, targetValue: 100 }).targetValue)
                .toBe('Level must be between 1 and 99');
        });

        it.each([1, 99])('accepts the skill level boundary %i', (targetValue) => {
            expect(validateGoal({ ...validSkill, targetValue }).targetValue).toBeUndefined();
        });
    });

    describe('XP per hour', () => {
        it.each([['empty', ''], ['null', null], ['missing', undefined]])(
            'is optional (%s)',
            (_label, xpPerHour) => {
                expect(validateGoal({ ...validSkill, xpPerHour }).xpPerHour).toBeUndefined();
            },
        );

        it.each([
            ['zero', 0],
            ['negative', -1],
            ['a decimal', 1.5],
            ['not a number', 'abc'],
        ])('rejects a rate that is %s', (_label, xpPerHour) => {
            expect(validateGoal({ ...validSkill, xpPerHour }).xpPerHour)
                .toBe('Must be a whole number greater than 0');
        });
    });

    describe('notes', () => {
        it('accepts notes of exactly 500 characters', () => {
            expect(validateGoal({ ...validSkill, notes: 'a'.repeat(500) }).notes).toBeUndefined();
        });

        it('rejects notes longer than 500 characters', () => {
            expect(validateGoal({ ...validSkill, notes: 'a'.repeat(501) }).notes)
                .toBe('Notes must be 500 characters or fewer');
        });
    });

    it('reports several problems at once', () => {
        const errors = validateGoal({ type: 'SKILL', target: '', targetValue: '', xpPerHour: 0, notes: '' });

        expect(Object.keys(errors).sort()).toEqual(['target', 'targetValue', 'xpPerHour']);
    });
});