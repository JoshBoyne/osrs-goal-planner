import {SKILLS} from '../constants/skills.js'

export function validateGoal(goal){
    console.log('validating target:', JSON.stringify(goal.target), 'type:', goal.type);
    const errors ={};

    if(!goal.target || !goal.target.trim()){
        errors.target = goal.type === 'SKILL' ? 'Choose a skill' : 'Enter an item name';
    }else if(goal.type === 'SKILL' && !SKILLS.includes(goal.target)){
        errors.target = 'Unknown skill';
    }

    const value = Number(goal.targetValue);
    if(goal.targetValue === '' || !Number.isInteger(value) || value < 1){
        errors.targetValue = 'Must be a whole number of at least 1';
    }else if(goal.type === 'SKILL' && value > 99){
        errors.targetValue = 'Level must be between 1 and 99';
    }

    if(goal.xpPerHour !== '' && goal.xpPerHour != null){
        const rate = Number(goal.xpPerHour);
        if(!Number.isInteger(rate) || rate < 1){
            errors.xpPerHour = 'Must be a whole number greater than 0';
        }
    }

    if(goal.notes && goal.notes.length > 500){
        errors.notes = 'Notes must be below 500 characters';
    }
    return errors;
}