// Statistics only: no find/insert/update/remove privileges on application documents.
const admin = db.getSiblingDB('admin');
const roleName = 'donatrack_observability_metrics';
const user = process.env.MONGO_MONITOR_USERNAME || 'donatrack_observability';
if (user === process.env.MONGO_INITDB_ROOT_USERNAME) throw new Error('Monitoring user must differ from root');
const existingUser = admin.getUser(user);
if (existingUser && !existingUser.roles.some(role => role.role === roleName && role.db === 'admin'))
  throw new Error('Refusing to overwrite an account not managed by observability');
const privileges = [
  {resource: {db: 'admin', collection: 'system.users'}, actions: ['indexStats']},
  {resource: {db: 'admin', collection: 'system.version'}, actions: ['indexStats']},
];
const inherited = [{role: 'clusterMonitor', db: 'admin'}];
if (admin.getRole(roleName)) admin.updateRole(roleName, {privileges, roles: inherited});
else admin.createRole({role: roleName, privileges, roles: inherited});
const password = process.env.MONGO_MONITOR_PASSWORD || process.env.MONGO_INITDB_ROOT_PASSWORD;
if (!password) throw new Error('MONGO_MONITOR_PASSWORD is required');
const roles = [{role: roleName, db: 'admin'}];
if (admin.getUser(user)) admin.updateUser(user, {pwd: password, roles});
else admin.createUser({user, pwd: password, roles});
print('MongoDB observability statistics account configured');
