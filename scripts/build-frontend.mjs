import { spawnSync } from 'node:child_process';
import { join, resolve } from 'node:path';
import { copyFileSync, readFileSync, writeFileSync } from 'node:fs';

const frontend = resolve('node_modules/@hexlet/java-task-manager-frontend');
const frontendVersion = JSON.parse(readFileSync(join(frontend, 'package.json'), 'utf8')).version;
if (frontendVersion !== '1.0.26') {
  throw new Error(`Review status controls before building frontend ${frontendVersion}`);
}
const taskComponents = join(frontend, 'src/components/tasks');
copyFileSync(resolve('scripts/frontend/StatusFields.tsx'), join(taskComponents, 'StatusFields.tsx'));
for (const file of ['TaskCreate.tsx', 'TaskEdit.tsx', 'TaskList.tsx', 'TaskShow.tsx']) {
  const path = join(taskComponents, file);
  let source = readFileSync(path, 'utf8').replaceAll('\r\n', '\n');
  const field = file === 'TaskShow.tsx' ? 'StatusField' : 'StatusInput';
  const replacement = file === 'TaskShow.tsx'
    ? '<StatusField />'
    : file === 'TaskList.tsx'
      ? '<StatusInput key="status" fullWidth source="status" alwaysOn />'
      : '<StatusInput fullWidth source="status" />';
  const pattern = file === 'TaskShow.tsx'
    ? /<ReferenceField fullWidth source="status" reference="task_statuses" \/>/
    : /<ReferenceInput\b[^>]*source="status"[^>]*>\s*<SelectInput optionText="name" optionValue="slug" \/>\s*<\/ReferenceInput>/;
  if (pattern.test(source)) {
    source = source.replace(pattern, replacement);
  } else if (!source.includes(replacement)) {
    throw new Error(`Expected status control was not found in ${file}`);
  }
  const fieldImport = `import { ${field} } from "./StatusFields";`;
  if (!source.includes(fieldImport)) {
    source = `${fieldImport}\n${source}`;
  }
  if (file === 'TaskCreate.tsx' || file === 'TaskEdit.tsx') {
    source = source.replace(/^  SelectInput,\n/m, '');
  }
  writeFileSync(path, source);
}

const shell = process.platform === 'win32'
  ? join(process.env.ProgramFiles ?? 'C:/Program Files', 'Git', 'bin', 'bash.exe')
  : 'bash';
const script = join(frontend, 'bin/build.sh');
const result = spawnSync(shell, [script.replaceAll('\\', '/')], { stdio: 'inherit' });
if (result.error) {
  console.error(result.error.message);
}
if (result.status === 0) {
  const index = resolve('src/main/resources/static/index.html');
  const html = readFileSync(index, 'utf8').replace('<title>Vite + React + TS</title>', '<title>Task Manager</title>');
  writeFileSync(index, html);
}
process.exit(result.status ?? 1);
