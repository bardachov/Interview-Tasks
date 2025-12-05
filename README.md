# Interview-Tasks

Collection of interview tasks with solutions - one file per task.

## Setup

```bash
npm install
```

## Running a Task

```bash
npx ts-node src/example-task.ts
```

Or using the npm script:

```bash
npm run task src/example-task.ts
```

## Adding a New Task

Create a new `.ts` file in the `src/` directory:

```typescript
// src/my-task.ts

function solution(input: any): any {
  // Your solution here
}

// Test
console.log(solution(testInput));
```

Then run it:

```bash
npx ts-node src/my-task.ts
```
